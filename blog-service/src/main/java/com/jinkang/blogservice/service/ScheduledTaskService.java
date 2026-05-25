package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.ScheduledTaskConfig;
import com.jinkang.blogservice.entity.ScheduledTaskLog;

import java.util.List;

/**
 * 定时任务服务接口
 */
public interface ScheduledTaskService {

    /**
     * 获取当前任务配置
     */
    ScheduledTaskConfig getConfig();

    /**
     * 保存/更新任务配置
     */
    ScheduledTaskConfig saveConfig(ScheduledTaskConfig config);

    /**
     * 手动触发一次邮件发送
     */
    void triggerNow();

    /**
     * 获取任务运行状态
     */
    ScheduledTaskConfig getTaskStatus();

    /**
     * 获取执行日志列表
     */
    List<ScheduledTaskLog> getLogs();

    /**
     * 执行定时任务：组装邮件内容并发送
     */
    void executeScheduledTask();
}