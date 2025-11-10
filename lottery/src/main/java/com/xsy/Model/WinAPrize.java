package com.xsy.Model;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WinAPrize {
    // 抽奖的业务id
    private Long lotteryId;
    // 中奖的等级
    private int prizeId;
}
