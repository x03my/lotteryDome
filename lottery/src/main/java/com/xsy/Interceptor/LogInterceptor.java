package com.xsy.Interceptor;


import cn.hutool.core.date.StopWatch;
import cn.hutool.core.lang.UUID;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/*
    拦截器
    切面 增强方法
 */
/*@Aspect
@Component*/
@Slf4j
public class LogInterceptor {


    // 添加拦截器 先数据库添加数据

//    @Around("execution(* com.xsy.Controller.LotteryController.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {

        // 计时

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        // 执行业务
        String uuid = UUID.randomUUID().toString();

        // 输出请求日志
        log.info("request start，id: {},", uuid);

        Object proceed = joinPoint.proceed();


        stopWatch.stop();
        // 输出相应日志
        log.info("request start，id: {}, time : {}", uuid , stopWatch.getLastTaskTimeMillis());

        return proceed;
    }


}
