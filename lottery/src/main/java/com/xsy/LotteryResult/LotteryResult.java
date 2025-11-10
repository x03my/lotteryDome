package com.xsy.LotteryResult;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class LotteryResult<T> {
    private int code;
    private String message;
    private T data;


    public static <T> LotteryResult success(T data){
        return new LotteryResult(200, "success", data);
    }


    public static <T> LotteryResult success(int code , T data){
        return new LotteryResult(code, "success", data);
    }

    public static <T> LotteryResult success(int code , String msg,T data){
        return new LotteryResult(code, msg, data);
    }


    public static <T> LotteryResult error(T data){
        return new LotteryResult(200, "success", data);
    }

    public static <T> LotteryResult error(int code ,T data){
        return new LotteryResult(code, "success", data);
    }

    public static <T> LotteryResult error(int code ,String msg,T data){
        return new LotteryResult(code, msg, data);
    }


}
