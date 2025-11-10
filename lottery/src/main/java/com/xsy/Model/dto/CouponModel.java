package com.xsy.Model.dto;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.checkerframework.checker.units.qual.A;
import org.checkerframework.checker.units.qual.N;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("coupon")
public class CouponModel {

    @TableId(type = IdType.ASSIGN_ID)
    private long id;
    private long prizeId;
    private long code;
    private Date sysUpdated;
    private Date sysCreated;
    private int sysStatus;
}
