package com.jinkang.blogservice.enumerate;

/**
 * 定时任务间隔类型枚举
 */
public enum TaskIntervalTypeEnum {

    CRON("Cron表达式"),
    FIXED_RATE("固定频率");

    private String data;

    TaskIntervalTypeEnum(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}