package com.xsy.Eunms;

public enum PrizeStatus {
    /*
     *      中奖奖品状态
     */

    NORMAL(1, "正常、未使用"),
    VOID(2, "已经废弃"),
    USED(3, "已经使用"),
    ;

    PrizeStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private int code;
    private String desc;

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
