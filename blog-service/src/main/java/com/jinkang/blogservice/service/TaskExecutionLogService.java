package com.jinkang.blogservice.service;

import java.util.List;
import java.util.Map;

/**
 * 任务执行日志服务接口
 */
public interface TaskExecutionLogService {

    /**
     * 记录任务执行日志
     */
    void logTaskExecution(String module, String taskName, long durationMs, String status,
                          String resultSummary, String errorMessage);

    /**
     * 获取日志列表（分页）
     * 返回 {result: [...], totalSize: N}
     */
    Map<String, Object> getLogList(String module, String status, int pageNum, int pageSize);

    /**
     * 获取今日统计
     */
    List<Map<String, Object>> getTodayStats();
}
