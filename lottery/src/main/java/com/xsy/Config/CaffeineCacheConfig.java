package com.xsy.Config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CaffeineCacheConfig{

    // 注入spring容器
    @Bean
    public CaffeineCacheManager LotteryRange(){
        // 配置缓存
        Caffeine<Object, Object> build = Caffeine.newBuilder()
                // 最大条数 淘汰策略lur
                .maximumSize(10_000)
                // 写入后过期
                .expireAfterWrite(1, TimeUnit.DAYS)
                // 访问后过期
                .expireAfterAccess(6, TimeUnit.HOURS)
                // 统计信息
                .recordStats();

        // 创建 caffeine 缓存管理器
        CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager();
        caffeineCacheManager.setCaffeine(build);
        caffeineCacheManager.setCacheNames(Collections.singletonList("lotteryRange"));
        return caffeineCacheManager;
    }

}
