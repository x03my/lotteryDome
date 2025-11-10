package com.xsy.Eunms;


import lombok.Data;
import org.springframework.stereotype.Component;

public enum LotteryCode {
    // 只有抽奖成功才返回200
    SUCCESS(200,"成功"),
    // 没有中奖
    NOT_WIN(2000,"没有中奖"),
    // 抽奖次数达到上限
    OVER_LIMIT(2001,"今日抽奖达到上限"),
    
    ;

    private int code;
    private String name;

    LotteryCode(int code , String name){
        this.code = code;
        this.name = name;
    }
    public int getCode() {
        return code;
    }
    public String getName() {
        return name;
    }
}
