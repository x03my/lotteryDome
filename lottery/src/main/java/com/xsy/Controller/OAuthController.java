package com.xsy.Controller;



/*
    认证
 */
import com.xsy.Eunms.LotteryCode;
import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Model.dto.UserModel;
import com.xsy.Server.RegisterServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/oauth")
public class OAuthController {

    @Autowired
    private RegisterServer registerServer;



    @PostMapping("/login")
    public LotteryResult login(){
        return LotteryResult.success(LotteryCode.SUCCESS.getCode() ,"登录成功");
    }

    @PostMapping("/register")
    public LotteryResult register(@RequestBody UserModel userModel){
        LotteryResult register = registerServer.register(userModel);
        return register;
    }




}

