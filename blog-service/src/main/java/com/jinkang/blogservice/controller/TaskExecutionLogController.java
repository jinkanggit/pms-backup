package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.service.TaskExecutionLogService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Api(tags = "任务执行日志")
@RestController
@RequestMapping("/api/task-log")
public class TaskExecutionLogController {

    @Resource
    private TaskExecutionLogService taskExecutionLogService;

    @ApiOperation("获取任务执行日志列表")
    @GetMapping("/list")
    public JsonResult<Map<String, Object>> getLogList(@RequestParam(defaultValue = "1") int pageNum,
                                                      @RequestParam(defaultValue = "20") int pageSize,
                                                      @RequestParam(required = false) String module,
                                                      @RequestParam(required = false) String status) {
        Map<String, Object> data = taskExecutionLogService.getLogList(module, status, pageNum, pageSize);
        return JsonResult.success(data);
    }

    @ApiOperation("获取今日任务执行统计")
    @GetMapping("/stats")
    public JsonResult<List<Map<String, Object>>> getStats() {
        List<Map<String, Object>> stats = taskExecutionLogService.getTodayStats();
        return JsonResult.success(stats);
    }
}
