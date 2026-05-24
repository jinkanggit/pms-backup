package com.jinkang.blogservice.enumerate;

public enum EventPriorityEnum {

    URGENT("紧急", 1),
    HIGH("高", 2),
    MEDIUM("中", 3),
    LOW("低", 4);

    private String data;
    private int level;

    EventPriorityEnum(String data, int level) {
        this.data = data;
        this.level = level;
    }

    public String getData() {
        return data;
    }

    public int getLevel() {
        return level;
    }
}
