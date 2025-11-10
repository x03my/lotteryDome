package com.xsy.Server;

import com.xsy.LotteryResult.LotteryResult;

public interface ResultHistoryServer {

    LotteryResult getLotteryUserHistory(Long userId);


    LotteryResult getLotteryLotteryHistory(Long userId , Long lotteryId);
}
