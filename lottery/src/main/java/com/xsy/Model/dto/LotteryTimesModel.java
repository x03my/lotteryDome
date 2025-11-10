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
@TableName("lottery_times")
public class LotteryTimesModel {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private long userId;
    private long lotteryId;
    private String day;
    private long num;
    private Date sysUpdated;
    private Date sysCreated;
}
