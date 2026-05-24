package com.jinkang.blogservice.enumerate;

public enum RecurrenceTypeEnum {

    NONE("不重复", 0),
    DAILY("每天", 1),
    WEEKLY("每周", 2),
    MONTHLY("每月", 3),
    YEARLY("每年", 4);

    private String data;
    private int code;

    RecurrenceTypeEnum(String data, int code) {
        this.data = data;
        this.code = code;
    }

    public String getData() {
        return data;
    }

    public int getCode() {
        return code;
    }
}
