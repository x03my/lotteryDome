package com.xsy.Server.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xsy.Config.CaffeineCacheConfig;
import com.xsy.Config.SnowflakeConfig;
import com.xsy.Constants.Constants;
import com.xsy.Eunms.LotteryCode;
import com.xsy.Eunms.PrizeStatus;
import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Mapper.BlackUserMapper;
import com.xsy.Mapper.LotteryMapper;
import com.xsy.Mapper.LotteryResultMapper;
import com.xsy.Mapper.LotteryTimesMapper;
import com.xsy.Model.ResultDto;
import com.xsy.Model.WinAPrize;
import com.xsy.Model.dto.BlackUserModel;
import com.xsy.Model.dto.LotteryModel;
import com.xsy.Model.dto.LotteryResultModel;
import com.xsy.Model.dto.LotteryTimesModel;
import com.xsy.Parameter.ParameterConfig;
import com.xsy.Server.LotteryServer;
import com.xsy.Utils.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import static java.util.Comparator.comparingDouble;



@Service
@Slf4j
public class LotteryServerImpl extends ServiceImpl<LotteryMapper,LotteryModel> implements LotteryServer {

    @Autowired
    private RedissonClient redissonClient;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ParameterConfig parameterConfig;

    @Autowired
    private LotteryMapper lotteryMapper;

    @Autowired
    private LotteryResultMapper lotteryResultMapper;

    @Autowired
    private CaffeineCacheConfig caffeineCacheConfig;
    @Autowired
    private SnowflakeConfig snowflakeConfig;
    @Autowired
    private LotteryTimesMapper lotteryTimesMapper;

    @Autowired
    private BlackUserMapper blackUserMapper;


    @Override
    public LotteryResult lotteryServer(Long userId, Long lotteryId, String ip) {

        try{
            // 判断当前用户是不是黑名单
            int blackUser = isBlackUser(userId, lotteryId);
            if (blackUser == 0) {
                log.info("当前用户 - userID : {} - 在黑名单中", userId);
                return LotteryResult.success(LotteryCode.NOT_WIN.getCode() ,"未中奖!");
            }else if( blackUser == 2){
                log.info("当前用户 - userID : {} - {} -没有抽奖次了", userId, new Date());
                return LotteryResult.success(LotteryCode.OVER_LIMIT.getCode(), LotteryCode.OVER_LIMIT.getName());
            }
            // 判断当前ip是不是黑名单
            int blackIp = isBlackIP(ip, lotteryId , userId);
            if (blackIp  == 0) {
                log.info("当前用户 - userID : {} - 在黑名单中", userId);
                return LotteryResult.success(LotteryCode.NOT_WIN.getCode() ,"未中奖!");
            } else if(blackIp == 2){
                log.info("当前用户 - userID : {} - {} -没有抽奖次了", userId, new Date());
                return LotteryResult.success(LotteryCode.OVER_LIMIT.getCode(), LotteryCode.OVER_LIMIT.getName());
            }
            // 判断抽奖次数
            long i = lotteryCount(userId, lotteryId);
            if (i > parameterConfig.getMaxUserLottery()) {
                log.info("当前用户 - userID : {} - {} -没有抽奖次了", userId, new Date());
                return LotteryResult.success(LotteryCode.OVER_LIMIT.getCode(), LotteryCode.OVER_LIMIT.getName());
            }

            // 判断用户是否已经有奖，有奖则返回
            WinAPrize winAPrize = isWinAPrize(userId, lotteryId);
            if ( winAPrize != null) {
                log.info("当前用户 - userID : {} - 已经中奖次了，奖品:{}", userId, JSONUtil.toJsonString(winAPrize));
                return LotteryResult.success(LotteryCode.SUCCESS.getCode() , JSONUtil.toJsonString(winAPrize));
            }
            // 没中奖可以继续抽 并判断当前抽奖次数
            // 中奖等级  0 表示未中奖
            LotteryResultModel lottery = getLottery(lotteryId, userId);
            if (lottery != null) {
                return LotteryResult.success(LotteryCode.SUCCESS.getCode() ,"恭喜你中奖了" ,JSONUtil.toJsonString(lottery));
            }
            return LotteryResult.success(LotteryCode.NOT_WIN.getCode() , "你未奖了");
        } catch (Exception e) {
            log.info("<UNK> - userID : {} - <UNK>", userId);
            log.error("抽奖接口异常 ： ",e.getMessage(), e);
            return LotteryResult.success(LotteryCode.NOT_WIN.getCode() , "你未奖了");
        }
    }

    @Override
    public LotteryResult deleteLottery(Long userId , Long lotteryModel) {
        int i = lotteryMapper.deleteById(lotteryModel);
        return i != 0? LotteryResult.success("删除成功"):LotteryResult.success("删除失败");
    }

    @Override
    public LotteryResult queryLottery() {
        List<LotteryModel> lotteryModels;
        LambdaQueryWrapper<LotteryModel> wrapper = new LambdaQueryWrapper<>();
        // 先按id升序排序，相同id的记录会自然放在一起
        wrapper.orderByAsc(LotteryModel::getId);
        // 再按prizecode进行排序，可以根据需要选择升序或降序
        wrapper.orderByAsc(LotteryModel::getPrizeCode);
        lotteryModels = lotteryMapper.selectList(wrapper);
        if (lotteryModels.isEmpty()) {
            return LotteryResult.success("查询失败");
        }
        List<ResultDto> resultDtos = new ArrayList<>();
        // 构造返回结果
        ResultDto resultDto = new ResultDto();
        List<LotteryModel> list = Collections.emptyList();
        int index = 0;
        for (int i = 0; i < lotteryModels.size(); i++) {
            if (!lotteryModels.get(index).getId().equals(lotteryModels.get(i).getId())) {
                resultDto.setLotteryModels(list);
                resultDtos.add(resultDto);
                index = i;
            }
            if ( lotteryModels.get(i).getPrizeOrder() == 0){
                list = new ArrayList<>();
                resultDto.setTitle(lotteryModels.get(i).getTitle());
                resultDto.setLotteryId(lotteryModels.get(i).getId());
                continue;
            }



            list.add(lotteryModels.get(i));
            if ( i == lotteryModels.size() - 1){
                resultDto.setLotteryModels(list);
                resultDtos.add(resultDto);
            }
        }
//        ResultDto resultDto = new ResultDto();
//        resultDto.setTitle(lotteryModels.get(0).getTitle());
//        lotteryModels.remove(0);
//        resultDto.setLotteryModels(lotteryModels);
        return LotteryResult.success(LotteryCode.SUCCESS.getCode(), "查询成功", JSONUtil.toJsonString(resultDtos));
    }

    @Override
    public LotteryResult updateLottery(Long userId , LotteryModel lotteryModel) {
        return null;
    }

    @Override
    public LotteryResult addLottery(Long userId , List<LotteryModel> lotteryList , String ip) {
        long lotteryId = snowflakeConfig.getSnowflakeId().nextId();
        // 添加抽奖业务id
        for (int i = 0; i < lotteryList.size(); i++) {
            lotteryList.get(i).setId(lotteryId);
            lotteryList.get(i).setSysIp(ip);
            lotteryList.get(i).setSysStatus(1);
        }
        boolean b = saveBatch(lotteryList);
        return b ? LotteryResult.success("添加成功"):LotteryResult.success("添加失败");
    }


    private LotteryResultModel getLottery(Long lotteryId , Long userId){
        LotteryResultModel lotteryResult = new LotteryResultModel();
        // 获取当前业务中奖区间
        String rangeCaffeineKey = Constants.CAFFEINE_LOTTERY_PRIZE_PREFIX + lotteryId;
        // 获取当前业务中奖区间
        // 从缓存管理器 根据缓存名字 获取缓存
        Cache lotteryRange = caffeineCacheConfig.LotteryRange().getCache("lotteryRange");
        // 获取缓存中的值
        Cache.ValueWrapper valueWrapper = lotteryRange.get(lotteryId);
        // 中奖区间
        Map<Long, double[]> CacheRange = null;
        List<Long> collect = null;
        if (valueWrapper != null) {
            Object o = valueWrapper.get();
            if ( o instanceof Map){
                CacheRange = (Map<Long, double[]>) o;
            }
        }else{
            // 本地缓存没有 从redis获取 存入本地缓存
            String rangeRedisKey = Constants.REDIS_LOTTERY_PRIZE_RANGE_PREFIX + lotteryId;
            // 获取中奖区间
            CacheRange = (Map<Long, double[]>) redisTemplate.opsForHash().get(rangeRedisKey , lotteryId.toString());
            if ( CacheRange == null ||  CacheRange.isEmpty()){
                // redis中没有值

                // 获取中奖概率区间
                CacheRange = prizeRange(lotteryId, userId);
                if ( CacheRange == null){
                    log.info("  CacheRange == null   cache -------> redis , 计算的区间错误 NULL  ");
                    return null;
                }
                log.info("  CacheRange != null   cache -------> redis , 计算的区间 ：{} " , JSONUtil.toJsonString(CacheRange));
                // 添加到redis
                // 后续需要完善一下，将JSONUtil.toJsonString(CacheRange)拆开存储
                redisTemplate.opsForHash().put(rangeRedisKey , lotteryId.toString() , JSONUtil.toJsonString(CacheRange));
            }
            // 放入缓存中
            // 再次检查  putIfAbsent只有在key不存在时写入
            /*lotteryRange.putIfAbsent(rangeCaffeineKey, range);*/
            // 覆盖旧值

            log.info("cache -------> redis , {} " , CacheRange);
            lotteryRange.put(lotteryId, CacheRange);
        }


        // 抽奖逻辑
        // 获取随机数  生成0-1的随机数（线程安全的随机数生成器）
        double random = ThreadLocalRandom.current().nextDouble();
        // 判断是否在区间内，返回奖品等级
        Long prize = matchRandomToPrize(random, CacheRange);
        if (prize == null) {
            // 未中奖
            return null;
        }
        // 中奖
        // 获取奖品  查看是否有库存 有则删除 没有则返回未中奖
        // 根据业务id查询 奖品情况
        /*String lockKey = Constants.REDIS_LOTTERY_LOCK_PREFIX + lotteryId;*/
        String prizeRedisKey = Constants.REDIS_LOTTERY_PRIZE_PREFIX + lotteryId;
        RLock lock = redissonClient.getLock(prizeRedisKey);
        boolean isLock = false;
        try {
            // 由于是中奖逻辑 无需等待和持有锁太久，返回null未中奖即可
            isLock = lock.tryLock(2, 1, TimeUnit.SECONDS);
            if (isLock){
                log.info("加锁成功");
                // 扣减库存
                Object o = redisTemplate.opsForHash().get(prizeRedisKey, prize);
                if ( (long)o < 1){
                    return null;
                }
                // 中奖需改库存
                Long decrement = redisTemplate.opsForHash().increment(prizeRedisKey , prize, -1L);
                lotteryResult.setPrizeId(lotteryId);  // 业务id
                lotteryResult.setPrizeCode(prize);  // 奖品等级
                lotteryResult.setUserId(userId);    // 用户id
                lotteryResult.setSysStatus(PrizeStatus.NORMAL.getCode()); // 状态
                // 添加记录
                lotteryResultMapper.insert(lotteryResult);
                //修改数据库数据
                UpdateWrapper<LotteryModel> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", lotteryId);
                updateWrapper.eq("prize_order", prize);
                updateWrapper.set("prize_number", decrement);
                lotteryMapper.update(updateWrapper);
            }
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            if ( isLock && lock.isHeldByCurrentThread()){
                lock.unlock();
                log.info("解锁成功");
                // 只有修改数据的才返回对象 其他返回null用于判断是否中奖
                return lotteryResult;
            }
        }
        return null;
    }

    /*
        根据概率设置中奖区间
     */
    private Map<Long , double[]> prizeRange(Long lotteryId , Long userId ){
        log.info("开始计算中奖区间》》》》》》》》  ， 当前业务id : {} " , lotteryId);
        List<LotteryModel> lotteryList = null;
        LambdaQueryWrapper<LotteryModel> lqw = new LambdaQueryWrapper<>();
        lqw.eq(LotteryModel::getId, lotteryId);
        /*lqw.le(LotteryModel::getTitle, 0);*/
        // 查询数据库
        lotteryList = lotteryMapper.selectList(lqw).stream()
                .sorted(comparingDouble(LotteryModel::getPrizeOrder))
                .collect(Collectors.toList());
        // 当前业务的key不存在
        if (lotteryList == null || lotteryList.isEmpty()){
            log.error("lotteryId : {} is null" ,lotteryId);
            BlackUserModel blackUserModel = new BlackUserModel();
            blackUserModel.setUserId(userId);
            blackUserModel.setLotteryId(lotteryId);
            blackUserMapper.insert(blackUserModel);
            // 不存在的业务id 直接将其加入黑名单
            String userKey = Constants.REDIS_GET_USER_BLACK_LOTTERY_PREFIX + lotteryId + ":"  + userId;
            redisTemplate.opsForHash().put(userKey, userId.toString(), 1);
            // 设置过期时间
            if (parameterConfig.getTimeUnit() != null ){
                redisTemplate.expire(userKey, 3 * 24 * 60 * 60 * 1000, parameterConfig.getTimeUnit());
            }else {
                redisTemplate.expire(userKey, 3 * 24 * 60 * 60 * 1000, TimeUnit.SECONDS);
            }
            return null;
        }
        // 设置中奖区间
        Map<Long , double[]> lotteryRang = calculateProbabilityIntervals(lotteryList);
        // 设置缓存
        String rangeCaffeineKey = Constants.CAFFEINE_LOTTERY_PRIZE_PREFIX + lotteryId;
        // 获取当前业务中奖区间
        // 从缓存管理器 根据缓存名字 获取缓存
        Cache cacheLotteryRange = caffeineCacheConfig.LotteryRange().getCache("lotteryRange");
        cacheLotteryRange.put(lotteryId , lotteryRang);
        return lotteryRang;
    }


    /*
        判断是否中奖 中奖返回等级
     */
    private Long matchRandomToPrize(double random , Map<Long , double[]> lotteryRang){

        if (lotteryRang == null || lotteryRang.isEmpty()){
            return null;
        }
        for ( Map.Entry<Long , double[]> entry : lotteryRang.entrySet()){
            double[] interval = entry.getValue();
            double start = interval[0];
            double end = interval[1];
            if ( random >= start && random < end){
                return entry.getKey();
            }
        }

        return null;
    }


    /*
        将大方法分解为小方法，提高性能，提高垃圾回收
     */

    // 当前用户是否中过奖
    private WinAPrize isWinAPrize(Long userId , Long lotteryId){
        // 用户key 当用户获奖后存入redis中 所有奖项存入同一个前缀
        String userKey = Constants.REDIS_GET_USER_LOTTERY_PREFIX + lotteryId + ":" + userId;
        Object s = redisTemplate.opsForHash().get(userKey , userId.toString());
        if (s == null) {
            return null;
        }
        String str = String.valueOf(s);
        String[] arr = str.split("-");
        WinAPrize winAPrize = new WinAPrize();
        winAPrize.setLotteryId(Long.valueOf(arr[0]));
        winAPrize.setPrizeId(Integer.valueOf(arr[1]));
        return winAPrize;
    }

    private Map<Long , double[]> calculateProbabilityIntervals(List<LotteryModel> lotteryList){
        Map<Long, double[]> lotteryRang = new LinkedHashMap<>();
        if ( lotteryList.get(0).getPrizeOrder() == 0){
            lotteryList.remove(0);
        }

        // 计算总概率
        double totalProbability =0;
        for( LotteryModel list : lotteryList){
            totalProbability += list.getPrizeCode();
        }
        // 处理概率超过1情况，按比例缩放
        // 是否超过1   可能有误差  浮点数有精度问题
        boolean needScale = totalProbability > 1.0001;
        double currentStart = 0;

        for (LotteryModel lottery : lotteryList) {
            // 获取当前的概率
            double probability = lottery.getPrizeCode();
            // 是否超过1
            if (needScale) {
                // 缩放
                probability = probability / totalProbability;
            }

            // 计算当前区间
            double currentEnd = currentStart + probability;
            currentStart = round(currentStart , 6);
            currentEnd = round(currentEnd , 6);
            lotteryRang.put(lottery.getPrizeOrder(), new double[]{currentStart, currentEnd});
            log.info("当前的PrizeOrder ： {} ， 中奖区间 ： {} " , lottery.getPrizeOrder() , new double[]{currentStart, currentEnd} );

            // 下一个区间的开始位置
            currentStart = currentEnd;
        }
        return lotteryRang;
    }

    private double round(double value , int scale){
        return new BigDecimal(value).setScale(scale , RoundingMode.HALF_UP).doubleValue();
    }



    // 判断用户抽奖次数
    private Long lotteryCount(Long userId , Long lotteryId){
        // 用户key 当用户获奖后存入redis中 所有奖项存入同一个前缀
        String userKey = Constants.REDIS_GET_USER_LOTTERY_COUNT_PREFIX + lotteryId + ":"  + userId;
        Object o = redisTemplate.opsForHash().get(userKey, userId.toString());
        if (o != null) {
            try {
                // 先转换为字符串再解析为数字，避免类型转换异常
                long count = Long.parseLong(o.toString());
                if (count > parameterConfig.getMaxUserLottery()) {
                    return (long)parameterConfig.getMaxUserLottery();
                }
            } catch (NumberFormatException e) {
                // 处理格式转换异常
                log.error("Redis数据格式错误，无法转换为数字: {}", o, e);
                // 可以考虑删除错误数据或进行其他处理
                redisTemplate.opsForHash().delete(userKey, userId.toString());
            }
        }

        Long increment = redisTemplate.opsForHash().increment(userKey, userId.toString(), 1);
        if (increment == 1) {
            // 设置时区
            ZoneId zoneId = ZoneId.of("Asia/Shanghai");
            // 获取明天凌晨时间
            ZonedDateTime zonedDateTime = LocalDate.now(zoneId).plusDays(1).atStartOfDay(zoneId);
            // 明天零时的毫秒值
            long time = zonedDateTime.toInstant().toEpochMilli();
            // 当前毫秒值
            long start = System.currentTimeMillis();
            // 设置过期时间，加上一小时内的毫秒值的随机值，放置大量key同时过期
            long end = time - start + RandomUtils.nextLong(0, 60 * 60 * 1000);
            // 设置key的过期时间
            if (  parameterConfig.getTimeUnit() != null){
                redisTemplate.expire(userKey, end , parameterConfig.getTimeUnit());
            }else {
                redisTemplate.expire(userKey, end , TimeUnit.SECONDS);
            }

        }
        // 格式化时间格式
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy:M:d");
        String format = currentDate.format(dateTimeFormatter);

        LotteryTimesModel lotteryTimesModel = new LotteryTimesModel();
        List<LotteryTimesModel> lotteryTimesModels = lotteryTimesMapper
                .selectList(new LambdaQueryWrapper<LotteryTimesModel>()
                        .eq(LotteryTimesModel::getUserId, userId)
                        .eq(LotteryTimesModel::getLotteryId, lotteryId));
        if ( lotteryTimesModels != null && lotteryTimesModels.size() != 0){
            lotteryTimesModel.setId(lotteryTimesModels.get(0).getId());
        }
        lotteryTimesModel.setUserId(userId);
        lotteryTimesModel.setLotteryId(lotteryId);
        lotteryTimesModel.setDay(format);
        lotteryTimesModel.setNum(increment);
        lotteryTimesMapper.insertOrUpdate(lotteryTimesModel);

        // 返回添加后的值
        return increment;

    }


    // 判断用户是否在黑名单
    private int isBlackUser(Long userId , Long lotteryId){
        /*// 构造黑名单key
        String userKey = Constants.REDIS_GET_USER_BLACK_LOTTERY_PREFIX + lotteryId.toString() + ":"  + userId.toString();
        Object s = redisTemplate.opsForHash().get(userKey , userId.toString());
        if ( s == null || StringUtils.isEmpty(s.toString()) ) {
            return 1;
        }
        Long l = lotteryCount(userId, lotteryId);
        if ( l > parameterConfig.getMaxUserLottery()){
            return 2;
        }
        return 0;*/

        // 构造黑名单key
        String userKey = Constants.REDIS_GET_USER_BLACK_LOTTERY_PREFIX + lotteryId.toString() + ":"  + userId.toString();
        // 注意这里将userId转换为String，与序列化器类型匹配
        Object s = redisTemplate.opsForHash().get(userKey , userId.toString());

        // 改进判空逻辑：先判断是否为null，再处理字符串转换
        if (s == null) {
            return 1;
        }

        // 处理s的类型（如果存储的是数字，直接转数字更安全）
        String sVal;
        if (s instanceof String) {
            sVal = (String) s;
        } else {
            // 如果存储的是数字类型（如Long），先转字符串
            sVal = s.toString();
        }

        if (StringUtils.isEmpty(sVal)) {
            return 1;
        }

        Long l = lotteryCount(userId, lotteryId);
        if (l > parameterConfig.getMaxUserLottery()){
            return 2;
        }
        return 0;
    }

    // 判断用户是否在黑名单
    private int isBlackIP(String ip , Long lotteryId , Long userId){
        String newIP = ip.replace(".", ":");
        // 构造黑名单key
        String userKey = Constants.REDIS_GET_USER_BLACK_LOTTERY_PREFIX + lotteryId + ":"  + newIP;
       /* LotteryModel lotteryModel = lotteryMapper.selectById(lotteryId);
        ZonedDateTime endTime = lotteryModel.getEndTime();
        ZoneId zoneId = ZoneId.of("Asia/Shanghai");
        long epochMilli = endTime.toInstant().toEpochMilli();
        long end = epochMilli - System.currentTimeMillis();*/
        Long l = lotteryCount(userId, lotteryId);
        if ( l > parameterConfig.getMaxIPLottery()) return 2;
        Object s = redisTemplate.opsForHash().get(userKey , ip);
        if ( s == null) {
            return 1;
        }
        return 0;
    }
}



