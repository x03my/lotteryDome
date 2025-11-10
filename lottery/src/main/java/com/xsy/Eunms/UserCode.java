package com.xsy.Eunms;


public enum UserCode {
    // 操作成功返回  登录/注册
    SUCCESS(200,"操作成功"),
    // 没有用户
    STAY_USER(2000,"用户存在"),
    // 抽奖次数达到上限
    FAIL(500,"操作错误"),
    ;

    private int code;
    private String name;

    UserCode(int code , String name){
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
