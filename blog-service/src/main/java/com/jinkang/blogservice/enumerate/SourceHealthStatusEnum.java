package com.jinkang.blogservice.enumerate;

public enum SourceHealthStatusEnum {

    NORMAL("正常"),
    TIMEOUT("超时"),
    INVALID("失效");

    private String data;

    SourceHealthStatusEnum(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
