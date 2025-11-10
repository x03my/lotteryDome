package com.xsy.Config;


import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.IdUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
public class SnowflakeConfig {



    @Bean
    public Snowflake getSnowflakeId(){

        // ip转为long取模
        long workerId = NetUtil.ipv4ToLong(NetUtil.getLocalhostStr()) % 32;

        // 区分不同数据 避免冲突
        long datacenterId = 1;
        return IdUtil.createSnowflake(workerId, datacenterId);
    }
}
