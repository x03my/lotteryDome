package com.xsy.Server;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Model.dto.LotteryModel;

import java.util.List;

public interface LotteryServer extends IService<LotteryModel> {

    LotteryResult lotteryServer(Long userId , Long lotteryId , String ip);


    LotteryResult deleteLottery(Long userId , Long lotteryModel);

    LotteryResult queryLottery();

    LotteryResult updateLottery(Long userId ,LotteryModel lotteryModel);

    LotteryResult addLottery(Long userId , List<LotteryModel> lotteryList , String ip);


}
