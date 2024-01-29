package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.DatabaseBackupModel;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.DatabaseService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 数据库相关操作
 */

@Api(tags = "公告管理")
@RestController
@RequestMapping("/database")
public class DatabaseController {

    @Resource
    DatabaseService databaseService;

    /**
     * 数据库备份
     */
    @ApiOperation(value = "数据库备份")
    @GetMapping("/backup")
    public JsonResult<Object> backup() {
        return JsonResult.success(databaseService.backupMySQLDatabase());
    }

    /**
     * 获取数据库备份文件信息
     */
    @ApiOperation(value = "数据库备份文件列表")
    @PostMapping("/list")
    public JsonResult<Object> list(@RequestBody @Valid PageRequestApi<PageBase> pageRequest) {
        PageResult<DatabaseBackupModel> databaseBackupPageResult = databaseService.getBackupPage(pageRequest.getBody().getPageRequest());
        return JsonResult.success(databaseBackupPageResult);
    }
}
