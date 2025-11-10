package com.xsy.Controller;


import cn.hutool.core.net.Ipv4Util;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xsy.Eunms.LotteryCode;
import com.xsy.Eunms.PrizeStatus;
import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Mapper.LotteryMapper;
import com.xsy.Mapper.LotteryResultMapper;
import com.xsy.Model.dto.LotteryModel;
import com.xsy.Model.dto.LotteryResultModel;

import com.xsy.Model.dto.UserModel;
import com.xsy.Server.LotteryServer;
import com.xsy.Utils.JSONUtil;

import com.xsy.Utils.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

//@RequestMapping("/lottery")
@RestController
@RequestMapping
@Slf4j
/*
    关于抽奖接口
 */
public class LotteryController {

    @Autowired
    private LotteryServer lotteryServer;
    @Autowired
    private LotteryMapper lotteryMapper;

    @Autowired
    private LotteryResultMapper lotteryResultMapper;


    @GetMapping ("/getLottery/{lotteryId}")
    @PreAuthorize("hasAuthority('test')")
    public LotteryResult getLottery(@PathVariable Long lotteryId , HttpServletRequest request){
        String authHeader = request.getHeader("Authorization");
        log.error("用户  authHeader:{}",authHeader);

        //  鉴权成功后获取用户id
        UserModel user = SecurityUtil.getUser();
        Long userId = user.getId();
        // 获取客户端ip
        String clientIp = getClientIp(request);
        log.info("用户id为：{}，客户端ip为：{}" , userId, clientIp);


        // 调用抽奖服务
        LotteryResult lotteryResult = lotteryServer.lotteryServer(userId, lotteryId, clientIp);

        LotteryResultModel lotteryModel = new LotteryResultModel();
        LotteryModel lott = lotteryMapper.selectOne(new LambdaQueryWrapper<LotteryModel>()
                .eq(LotteryModel::getId, lotteryId)
                .eq(LotteryModel::getPrizeOrder , 0L));
        if ( lott == null ){
            log.info("lotteryId : {} is null",  lotteryId);
            lotteryModel.setPrizeName("null");
        }
        lotteryModel.setPrizeName(lott.getTitle());
        log.info("活动名字 ： {}  " , lotteryModel.getPrizeName() );
        lotteryModel.setUserId(userId);  // 用户id
        lotteryModel.setPrizeId(lotteryId); // 业务id
        if ( lotteryResult.getCode() == LotteryCode.NOT_WIN.getCode()){
            lotteryModel.setPrizeCode(0L); // 0 代表未中奖
            lotteryResultMapper.insert(lotteryModel);
            log.info("用户id为：{}，客户端ip为：{}，业务id : {} , 未中奖", userId, clientIp , lotteryId);
            return LotteryResult.success(LotteryCode.NOT_WIN.getCode(),"非常遗憾，你未中奖！");
        }
        LotteryResultModel lotteryResultModel = JSONUtil.parseObject(lotteryResult.getData().toString(), LotteryResultModel.class);

        if ( lotteryResultModel == null || lotteryResultModel.getPrizeCode() == null){
            lotteryModel.setPrizeCode(0L); // 0 代表未中奖
            lotteryResultMapper.insert(lotteryModel);
            log.info("用户id为：{}，客户端ip为：{}，业务id : {} , 未中奖", userId, clientIp , lotteryId);
            return LotteryResult.success(LotteryCode.NOT_WIN.getCode(),"非常遗憾，你未中奖！");
        }
        lotteryModel.setPrizeCode(lotteryResultModel.getPrizeCode()); //奖品等级
        lotteryResultMapper.insert(lotteryModel);
        log.info("用户id为：{}，客户端ip为：{}，业务id : {} ,中奖信息为：{}", userId, clientIp, lotteryId ,lotteryResultModel);
        return LotteryResult.success(LotteryCode.SUCCESS.getCode() , "恭喜你中奖了"  , JSONUtil.toJsonString(lotteryResult));
    }


    @PostMapping("/addLottery")
    @PreAuthorize("hasAuthority('test')")
    public LotteryResult addLottery(@RequestBody List<LotteryModel> lotteryList , HttpServletRequest request){
        long userId = SecurityUtil.getUser().getId();
        String clientIp = getClientIp(request);

        lotteryServer.addLottery(userId , lotteryList , clientIp);


        return LotteryResult.success("创建成功");
    }

    @PostMapping("/updateLottery")
    @PreAuthorize("hasAuthority('test')")
    public LotteryResult updateLottery(@RequestBody LotteryModel lotteryModel){
        //  鉴权成功后获取用户id
        UserModel user = SecurityUtil.getUser();
        Long userId = user.getId();

        lotteryServer.updateLottery(userId , lotteryModel);


        return LotteryResult.success("修改成功");
    }

    @GetMapping ("/queryLottery")
    @PreAuthorize("hasAuthority('test')")
    public LotteryResult queryLottery(){
        //  鉴权成功后获取用户id
        UserModel user = SecurityUtil.getUser();
        Long userId = user.getId();

        LotteryResult lotteryResult = lotteryServer.queryLottery();

        return lotteryResult;
    }


    @GetMapping("/deleteLottery/{lotteryId}")
    @PreAuthorize("hasAuthority('test')")
    public LotteryResult deleteLottery(@PathVariable Long lotteryId){
        long userId = 0L;
        lotteryServer.deleteLottery( userId ,lotteryId);


        return LotteryResult.success("删除成功");
    }

    @GetMapping("/queryLotteryId/{id}")
    @PreAuthorize("hasAuthority('test')")
    public LotteryResult queryLottery(@PathVariable Long id){
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        System.out.println(principal);

        LotteryResult lotteryResult = lotteryServer.queryLottery();
        return lotteryResult;
    }



    private String getClientIp(HttpServletRequest request) {
        // 代理服务器转发的IP头（可能有多个，用逗号分隔）
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        // 如果没有代理，直接获取远程地址
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 处理多代理情况，取第一个非unknown的IP
        if (ip != null && ip.contains(",")) {
            String[] ips = ip.split(",");
            for (String s : ips) {
                if (!"unknown".equalsIgnoreCase(s.trim())) {
                    ip = s.trim();
                    break;
                }
            }
        }

        // 本地地址特殊处理（IPv6的本地地址转为IPv4显示）
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }

}
