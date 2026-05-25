package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.entity.ScheduledTaskConfig;
import com.jinkang.blogservice.entity.ScheduledTaskLog;
import com.jinkang.blogservice.service.ScheduledTaskService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Api(tags = "定时任务管理")
@RestController
@RequestMapping("/api/system/scheduled-task")
public class ScheduledTaskController {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskController.class);

    @Resource
    private ScheduledTaskService scheduledTaskService;

    @ApiOperation("获取定时任务配置")
    @GetMapping("/config")
    public JsonResult<ScheduledTaskConfig> getConfig() {
        return JsonResult.success(scheduledTaskService.getConfig());
    }

    @ApiOperation("保存定时任务配置")
    @PostMapping("/config")
    public JsonResult<ScheduledTaskConfig> saveConfig(@RequestBody ScheduledTaskConfig config) {
        log.info("保存定时任务配置");
        ScheduledTaskConfig saved = scheduledTaskService.saveConfig(config);
        return JsonResult.success(saved);
    }

    @ApiOperation("手动触发执行")
    @PostMapping("/trigger")
    public JsonResult<String> triggerNow() {
        log.info("手动触发定时任务");
        scheduledTaskService.triggerNow();
        return JsonResult.success("执行成功");
    }

    @ApiOperation("获取任务运行状态")
    @GetMapping("/status")
    public JsonResult<ScheduledTaskConfig> getStatus() {
        return JsonResult.success(scheduledTaskService.getTaskStatus());
    }

    @ApiOperation("获取执行日志")
    @GetMapping("/logs")
    public JsonResult<List<ScheduledTaskLog>> getLogs() {
        return JsonResult.success(scheduledTaskService.getLogs());
    }
}