package com.xsy.Model.dto;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.yaml.snakeyaml.events.Event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor

@TableName("prize")
public class LotteryModel {

    // 抽奖业务id
    private Long id;
    // 奖品名称
    private String title;
    // 中奖概率
    private  double prizeCode; // 0.1 代表10%
    // 抽奖周期  多少小时
    private int prizeTime;
    // 奖品图片
    private String img;

    // 奖品类型
    private int prizeType;
    // 奖品扩展数据
    private String prizeProfile;

    // 发奖计划
    private String prizePlan;
    // 发奖计划周期开始
    private Date prizeBegin;
    // 发奖周期结束
    private Date prizeEnd;
    // 奖品编号 从中奖率低的开始 从小到大分别代表 一等奖 二等奖 三等奖 。。。。
    private Long prizeOrder;
    // 该等级奖品总数
    private Long prizeTotal; // 0 无限  大于0 有限   小于0无奖品
    // 奖品中奖后剩余个数
    private Long prizeNumber;
    // 奖品开始时间
    private Date startTime;
    // 奖品结束时间
    private Date endTime;
    // 创建时间
    private Date sysCreated;
    // 修改时间
    private Date sysUpdated;
    // 状态 1 正常 2 删除
    private int sysStatus;
    // 创建人ip
    private String sysIp;
}
