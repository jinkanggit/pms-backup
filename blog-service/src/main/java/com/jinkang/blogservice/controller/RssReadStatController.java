package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.service.RssReadStatService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/rss/stat")
@Api(tags = "RSS阅读统计")
public class RssReadStatController {

    @Resource
    private RssReadStatService rssReadStatService;

    @PostMapping("/record")
    @ApiOperation(value = "记录文章阅读")
    public JsonResult<Void> recordRead(
            @RequestParam Integer articleId,
            @RequestParam(required = false) Integer readDurationSec,
            @RequestParam(required = false) Integer scrollPercent) {
        try {
            rssReadStatService.recordRead(articleId, readDurationSec, scrollPercent);
            return JsonResult.success();
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }

    @GetMapping("/overview")
    @ApiOperation(value = "获取阅读统计概览")
    public JsonResult<Map<String, Object>> getOverview() {
        try {
            Map<String, Object> stats = rssReadStatService.getOverviewStats();
            return JsonResult.success(stats);
        } catch (Exception e) {
            return JsonResult.error(e.getMessage());
        }
    }
}
