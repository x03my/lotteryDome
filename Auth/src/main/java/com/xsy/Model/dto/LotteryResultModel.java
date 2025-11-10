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

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long prizeId;
    private String prizeName;
    private int prizeType;
    private Long userId;
    // 中奖等级  奖品编号
    private Long prizeCode;
    private String prizeData;
    private Date sysCreated;
    private String sysIp;
    private int sysStatus;

}
