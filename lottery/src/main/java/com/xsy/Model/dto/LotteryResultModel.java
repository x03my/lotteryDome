package com.xsy.Model.dto;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor

/*
    中奖表
 */
@TableName("result")
public class LotteryResultModel {

    // 记录id
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    // 活动id
    private Long prizeId;
    //活动名字
    private String prizeName;
    // 奖品类型
    private int prizeType;
    // 用户id
    private Long userId;
    // 中奖等级  奖品编号 0 未中奖
    private Long prizeCode;
    // 中奖内容
    private String prizeData;
    // 抽奖时间
    private Date sysCreated;
    // 抽奖ip
    private String sysIp;
    // 状态 1-正常，2-删除，3-作弊
    private int sysStatus;

}
