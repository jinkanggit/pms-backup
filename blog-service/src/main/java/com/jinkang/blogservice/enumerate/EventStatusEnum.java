package com.jinkang.blogservice.enumerate;

/**
 * 事件状态枚举类
 * 定义个人事件的各种状态
 * author: Jinking
 */
public enum EventStatusEnum {

    /**
     * 待处理
     */
    PENDING("待处理"),

    /**
     * 进行中
     */
    IN_PROGRESS("进行中"),

    /**
     * 已完成
     */
    COMPLETED("已完成"),

    /**
     * 已取消
     */
    CANCELLED("已取消"),

    /**
     * 已逾期
     */
    OVERDUE("已逾期");

    /**
     * 状态描述
     */
    private String data;

    EventStatusEnum(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
