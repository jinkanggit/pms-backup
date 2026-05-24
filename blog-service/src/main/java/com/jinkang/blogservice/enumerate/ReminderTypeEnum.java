package com.jinkang.blogservice.enumerate;

public enum ReminderTypeEnum {

    NONE("不提醒", 0),
    SMS("短信提醒", 1),
    EMAIL("邮件提醒", 2),
    WECHAT("微信提醒", 3),
    APP_PUSH("应用推送", 4);

    private String data;
    private int code;

    ReminderTypeEnum(String data, int code) {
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
