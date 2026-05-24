package com.jinkang.blogservice.enumerate;

public enum EventStatusEnum {

    PENDING("待处理"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    CANCELLED("已取消"),
    OVERDUE("已逾期");

    private String data;

    EventStatusEnum(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
