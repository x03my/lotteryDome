package com.xsy.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;
import org.springframework.security.oauth2.provider.token.store.JwtTokenStore;

/**
 * @author Administrator
 * @version 1.0
 **/
@Configuration
public class TokenConfig {

    String SIGNING_KEY = "mq123";



    @Autowired
    @Lazy
    private JwtAccessTokenConverter accessTokenConverter;

    @Bean
    public TokenStore tokenStore() {
        return new JwtTokenStore(accessTokenConverter());
    }

    @Bean
    // 定义一个名为accessTokenConverter的Bean
    public JwtAccessTokenConverter accessTokenConverter() {
        // 创建一个JwtAccessTokenConverter对象
        JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
        // 设置签名密钥
        converter.setSigningKey(SIGNING_KEY);
        // 返回JwtAccessTokenConverter对象
        return converter;
    }


}
