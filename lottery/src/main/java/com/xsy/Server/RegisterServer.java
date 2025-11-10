package com.xsy.Server;

import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Model.dto.UserModel;

public interface RegisterServer {


    LotteryResult register(UserModel userModel);
}
