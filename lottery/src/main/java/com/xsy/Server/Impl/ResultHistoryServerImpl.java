package com.xsy.Server.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xsy.Eunms.LotteryCode;
import com.xsy.LotteryResult.LotteryResult;
import com.xsy.Mapper.LotteryResultMapper;
import com.xsy.Model.dto.LotteryResultModel;
import com.xsy.Server.ResultHistoryServer;
import com.xsy.Utils.JSONUtil;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ResultHistoryServerImpl implements ResultHistoryServer {


    @Autowired
    private LotteryResultMapper lotteryResultMapper;


    @Override
    public LotteryResult getLotteryUserHistory(Long userId) {

        LambdaQueryWrapper<LotteryResultModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryResultModel::getUserId, userId);
        List<LotteryResultModel> lotteryResultModels = lotteryResultMapper.selectList(wrapper);
        if ( lotteryResultModels == null || lotteryResultModels.isEmpty()) {
            return null;
        }
        return LotteryResult.success(LotteryCode.SUCCESS.getCode() , JSONUtil.toJsonString(lotteryResultModels));
    }

    @Override
    public LotteryResult getLotteryLotteryHistory(Long userId, Long lotteryId) {
        LambdaQueryWrapper<LotteryResultModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LotteryResultModel::getUserId, userId).eq(LotteryResultModel::getPrizeId, lotteryId);
        List<LotteryResultModel> lotteryResultModels = lotteryResultMapper.selectList(wrapper);
        if ( lotteryResultModels == null || lotteryResultModels.isEmpty()) {
            return null;
        }
        return LotteryResult.success(LotteryCode.SUCCESS.getCode() , JSONUtil.toJsonString(lotteryResultModels));
    }
}
