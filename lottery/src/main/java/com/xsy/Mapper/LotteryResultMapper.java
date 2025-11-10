package com.xsy.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xsy.Model.dto.LotteryModel;
import com.xsy.Model.dto.LotteryResultModel;
import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface LotteryResultMapper extends BaseMapper<LotteryResultModel> {
}
