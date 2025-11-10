package com.xsy.Constants;

public class Constants {



    // caffeine本地缓存框架的  key
    public static String CAFFEINE_LOTTERY_PRIZE_PREFIX = "lottery:prize:";

    // redis中业务id 奖品key
    public static String REDIS_LOTTERY_PRIZE_PREFIX = "lottery:prize:";
    // redis中奖区间key
    public static String REDIS_LOTTERY_PRIZE_RANGE_PREFIX = "lottery:prize:range:";
    // 锁 当同时出现中奖者时才开始获取锁
    public static String REDIS_LOTTERY_LOCK_PREFIX = "lottery:lock:";
    // 中奖者存入redis的这个key中，防止二次抽取，只能中奖一次活动结束
    public static String REDIS_GET_USER_LOTTERY_PREFIX = "lottery:user:";
    // 中奖者存入redis的这个key中，防止二次抽取，只能中奖一次活动结束
    public static String REDIS_GET_USER_LOTTERY_COUNT_PREFIX = "lottery:user:count";
    // 恶意用户黑名单
    public static String REDIS_GET_USER_BLACK_LOTTERY_PREFIX = "lottery:black:user:";
    // 恶意用户黑名单
    public static String REDIS_GET_IP_BLACK_LOTTERY_PREFIX = "lottery:black:ip:";
}
