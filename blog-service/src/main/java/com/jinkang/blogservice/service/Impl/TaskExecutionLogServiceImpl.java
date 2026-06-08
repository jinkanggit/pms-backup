package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.TaskExecutionLog;
import com.jinkang.blogservice.repository.TaskExecutionLogRepository;
import com.jinkang.blogservice.service.TaskExecutionLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskExecutionLogServiceImpl implements TaskExecutionLogService {

    private static final Logger log = LoggerFactory.getLogger(TaskExecutionLogServiceImpl.class);

    @Resource
    private TaskExecutionLogRepository taskExecutionLogRepository;

    @Override
    public void logTaskExecution(String module, String taskName, long durationMs, String status,
                                 String resultSummary, String errorMessage) {
        TaskExecutionLog taskLog = new TaskExecutionLog();
        taskLog.setModule(module);
        taskLog.setTaskName(taskName);
        taskLog.setDurationMs(durationMs);
        taskLog.setStatus(status);
        taskLog.setResultSummary(resultSummary);
        taskLog.setErrorMessage(errorMessage);
        try {
            taskExecutionLogRepository.save(taskLog);
        } catch (Exception e) {
            log.error("保存任务执行日志失败: module={}, taskName={}", module, taskName, e);
        }
    }

    @Override
    public Map<String, Object> getLogList(String module, String status, int pageNum, int pageSize) {
        Page<TaskExecutionLog> page = taskExecutionLogRepository.selectByCondition(
                module, status, PageRequest.of(pageNum - 1, pageSize));

        Map<String, Object> data = new HashMap<>();
        data.put("result", page.getContent());
        data.put("totalSize", page.getTotalElements());
        return data;
    }

    @Override
    public List<Map<String, Object>> getTodayStats() {
        return taskExecutionLogRepository.selectTodayStats();
    }
}
