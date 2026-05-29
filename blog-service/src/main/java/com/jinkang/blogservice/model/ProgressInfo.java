package com.jinkang.blogservice.model;

import lombok.Data;

@Data
public class ProgressInfo {
    private int current;
    private int total;
    private boolean running;
    private String status;

    public static ProgressInfo idle() {
        ProgressInfo info = new ProgressInfo();
        info.setCurrent(0);
        info.setTotal(0);
        info.setRunning(false);
        info.setStatus("idle");
        return info;
    }

    public static ProgressInfo running(int current, int total) {
        ProgressInfo info = new ProgressInfo();
        info.setCurrent(current);
        info.setTotal(total);
        info.setRunning(true);
        info.setStatus("running");
        return info;
    }

    public static ProgressInfo completed(int total) {
        ProgressInfo info = new ProgressInfo();
        info.setCurrent(total);
        info.setTotal(total);
        info.setRunning(false);
        info.setStatus("completed");
        return info;
    }
}
