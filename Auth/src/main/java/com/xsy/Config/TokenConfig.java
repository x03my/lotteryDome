package com.xsy.Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.oauth2.provider.token.AuthorizationServerTokenServices;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;
import org.springframework.security.oauth2.provider.token.TokenEnhancerChain;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;
import org.springframework.security.oauth2.provider.token.store.JwtTokenStore;

import java.util.Arrays;

/*
*
 * @author Administrator
 * @version 1.0
 *
*/

@Configuration
public class TokenConfig {

    private String SIGNING_KEY = "mq123";




/*    private TokenStore tokenStore;

    // 使用setter注入
    @Autowired
    public void setTokenStore(TokenStore tokenStore) {
        this.tokenStore = tokenStore;
    }*/
    @Autowired
    @Lazy
    TokenStore tokenStore;
    @Autowired
    @Lazy
    private JwtAccessTokenConverter accessTokenConverter;


   /* private JwtAccessTokenConverter accessTokenConverter;


    // 使用setter注入
    @Autowired
    public void setJwtAccessTokenConverter(JwtAccessTokenConverter accessTokenConverter) {
        this.accessTokenConverter = accessTokenConverter;
    }
*/
/*
*
 * 创建并配置TokenStore Bean
 * TokenStore用于存储生成的令牌，在本实现中使用JWT存储方式
 *
 * @return TokenStore实例，使用JwtTokenStore实现

*/

    @Bean
    public TokenStore tokenStore() {
    // 使用JwtTokenStore实现，并通过accessTokenConverter()方法获取访问令牌转换器
    // JwtTokenStore将令牌以JWT格式存储，无需持久化到数据库
        return new JwtTokenStore(accessTokenConverter());
    }
    @Bean
    public JwtAccessTokenConverter accessTokenConverter() {
        JwtAccessTokenConverter converter = new JwtAccessTokenConverter();
        converter.setSigningKey(SIGNING_KEY);
        return converter;
    }

    //令牌管理服务
    @Bean(name="authorizationServerTokenServicesCustom")
    public AuthorizationServerTokenServices tokenService() {
        DefaultTokenServices service=new DefaultTokenServices();
        service.setSupportRefreshToken(true);//支持刷新令牌
        service.setTokenStore(tokenStore);//令牌存储策略

        TokenEnhancerChain tokenEnhancerChain = new TokenEnhancerChain();
        tokenEnhancerChain.setTokenEnhancers(Arrays.asList(accessTokenConverter));
        service.setTokenEnhancer(tokenEnhancerChain);

        service.setAccessTokenValiditySeconds(7200); // 令牌默认有效期2小时
        service.setRefreshTokenValiditySeconds(259200); // 刷新令牌默认有效期3天
        return service;
    }


}
