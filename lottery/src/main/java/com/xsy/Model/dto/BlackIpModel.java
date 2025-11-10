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
@TableName("black_ip")
public class BlackIpModel {
    @TableId(type = IdType.ASSIGN_ID)
    private long id;
    private String ip;

    private Date backTime;
    private Date sysUpdated;
    private Date sysCreated;

}
