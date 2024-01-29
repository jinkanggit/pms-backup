package com.jinkang.blogservice.enumerate;

public enum NoticeTypeEnum {

    //公告类型，默认0, 0-公告, 1-通知, 2-提醒

    DEFAULT("默认"),
    ANNOUNCEMENTS("公告"),
    NOTICES("通知"),
    REMINDERS("提醒");


    private String data;

    NoticeTypeEnum(String data) {
        this.data = data;
    }
}
