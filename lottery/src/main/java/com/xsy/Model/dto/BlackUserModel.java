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
@TableName("black_user")
public class BlackUserModel {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long userId;
    private Date backTime;
    private Date sysUpdated;
    private Date sysCreated;
    private Long lotteryId;
}
