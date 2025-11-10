package com.xsy.Server.Impl;


import com.alibaba.fastjson2.JSON;
import com.xsy.Mapper.UserMapper;
import com.xsy.Model.dto.UserModel;
import com.xsy.Server.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Mr.M
 * @version 1.0
 * @description TODO
 * @date 2023/2/24 10:37*/


@Slf4j
@Component
public class UserServiceImpl implements UserDetailsService {
    @Autowired
    UserMapper UserMapper;
    @Autowired
    ApplicationContext applicationContext;

    @Autowired
    private AuthService authService;



    //传入的请求认证的参数就是AuthParamsDto
    @Override
    public UserDetails loadUserByUsername(String s) throws UsernameNotFoundException {
        //将传入的json转成AuthParamsDto对象
        UserModel authParamsDto = null;
        try {
            authParamsDto = JSON.parseObject(s, UserModel.class);
        } catch (Exception e) {
            throw new RuntimeException("请求认证参数不符合要求");
        }

        //调用execute方法完成认证
        UserModel xcUserExt = authService.execute(authParamsDto);
        //封装xcUserExt用户信息为UserDetails
        //根据UserDetails对象生成令牌
        UserDetails userPrincipal = getUserPrincipal(xcUserExt);

        return userPrincipal;
    }

/**
     * @description 查询用户信息
     * @param xcUser  用户id，主键
     * @return com.xuecheng.ucenter.model.po.XcUser 用户信息
     * @author Mr.M
     * @date 2022/9/29 12:19*/


    public UserDetails getUserPrincipal(UserModel xcUser){
        String password = xcUser.getPassWord();
        String[] authorities=  {"test"};


        xcUser.setPassWord(null);
        //将用户信息转json
        String userJson = JSON.toJSONString(xcUser);
        UserDetails userDetails = User.withUsername(userJson).password(password).authorities(authorities).build();

        return  userDetails;
    }


}
