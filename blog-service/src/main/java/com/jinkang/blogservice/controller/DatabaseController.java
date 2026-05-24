package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.DatabaseBackupModel;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.service.DatabaseService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.Valid;
import java.io.File;

/**
 * 数据库相关操作
 */

@Api(tags = "数据库管理")
@RestController
@RequestMapping("/database")
public class DatabaseController {

    @Autowired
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

    /**
     * 下载备份文件
     */
    @ApiOperation(value = "下载备份文件")
    @GetMapping("/download/{sqlFileName}")
    public ResponseEntity<Resource> downloadBackup(@PathVariable String sqlFileName) {
        String filePath = "./backup/" + sqlFileName;
        File file = new File(filePath);
        
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        FileSystemResource resource = new FileSystemResource(file);
        
        String filename = sqlFileName;
        if (filename.contains("_backup_file")) {
            filename = filename.replace("_backup_file", "");
        }
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/sql"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + sqlFileName + "\"")
                .body(resource);
    }

    /**
     * 获取备份日志
     */
    @ApiOperation(value = "获取备份日志")
    @GetMapping("/log/{sqlFileName}")
    public JsonResult<String> getBackupLog(@PathVariable String sqlFileName) {
        String log = databaseService.getBackupLog(sqlFileName);
        return JsonResult.success(log);
    }

    /**
     * 删除备份文件
     */
    @ApiOperation(value = "删除备份文件")
    @DeleteMapping("/delete/{sqlFileName}")
    public JsonResult<Object> deleteBackup(@PathVariable String sqlFileName) {
        return JsonResult.success(databaseService.deleteDbBackup(sqlFileName));
    }
}
