package com.xsy.Server.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xsy.Eunms.LotteryCode;
import com.xsy.Eunms.UserCode;
import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Mapper.UserMapper;
import com.xsy.Model.dto.UserModel;
import com.xsy.Server.RegisterServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegisterServerImpl implements RegisterServer {


    @Autowired
    private UserMapper userMapper;


    @Override
    public LotteryResult register(UserModel userModel) {
        LambdaQueryWrapper<UserModel> lqw = new LambdaQueryWrapper<>();
        lqw.eq(UserModel::getUserName,userModel.getUserName());
        UserModel user = userMapper.selectOne(lqw);
        if (user != null){
            return LotteryResult.error(UserCode.STAY_USER.getCode(), UserCode.STAY_USER.getName());

        }

        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        // 加密密码
        userModel.setPassWord(bCryptPasswordEncoder.encode(userModel.getPassWord()));
        userMapper.insert(userModel);
        return LotteryResult.success(LotteryCode.SUCCESS.getCode() ,"注册成功,请返回登录");
    }
}
