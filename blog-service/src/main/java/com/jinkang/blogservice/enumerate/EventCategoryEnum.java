package com.jinkang.blogservice.enumerate;

public enum EventCategoryEnum {

    WORK("工作"),
    PERSONAL("个人"),
    HEALTH("健康"),
    STUDY("学习"),
    FINANCE("财务"),
    SHOPPING("购物"),
    TRAVEL("旅行"),
    FAMILY("家庭"),
    SOCIAL("社交"),
    OTHER("其他");

    private String data;

    EventCategoryEnum(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
