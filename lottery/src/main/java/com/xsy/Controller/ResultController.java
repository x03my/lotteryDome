package com.xsy.Controller;


import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Model.dto.UserModel;
import com.xsy.Server.ResultHistoryServer;
import com.xsy.Utils.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ResultController {

    @Autowired
    private ResultHistoryServer resultHistoryServer;

    @GetMapping("/lotteryhistory")
    public LotteryResult getLotteryHistory(){
        UserModel user = SecurityUtil.getUser();
        return resultHistoryServer.getLotteryUserHistory(user.getId());
    }

    @GetMapping("/lotteryhistoryId/{lotteryId}")
    public LotteryResult getLotteryHistory(@PathVariable Long lotteryId){
        UserModel user = SecurityUtil.getUser();
        return resultHistoryServer.getLotteryLotteryHistory(user.getId() , lotteryId);
    }

}
