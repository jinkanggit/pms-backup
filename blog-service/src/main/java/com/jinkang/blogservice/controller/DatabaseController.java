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
import org.springframework.web.multipart.MultipartFile;

import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.Valid;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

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
     * 校验文件名安全性，防止路径遍历攻击
     */
    private boolean isValidFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        // 只允许 .sql 后缀
        if (!fileName.endsWith(".sql")) {
            return false;
        }
        // 禁止路径遍历字符
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\") || fileName.contains(":")) {
            return false;
        }
        // 禁止以点开头的隐藏文件
        if (fileName.startsWith(".")) {
            return false;
        }
        return true;
    }

    /**
     * 下载备份文件
     */
    @ApiOperation(value = "下载备份文件")
    @GetMapping("/download/{sqlFileName}")
    public ResponseEntity<Resource> downloadBackup(@PathVariable String sqlFileName) {
        if (!isValidFileName(sqlFileName)) {
            return ResponseEntity.badRequest().build();
        }

        String filePath = "./backup/" + sqlFileName;
        File file = new File(filePath);

        // 确保文件在备份目录内（防止符号链接等绕过）
        try {
            String canonicalPath = file.getCanonicalPath();
            String backupDir = new File("./backup/").getCanonicalPath();
            if (!canonicalPath.startsWith(backupDir)) {
                return ResponseEntity.badRequest().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        FileSystemResource resource = new FileSystemResource(file);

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
        if (!isValidFileName(sqlFileName)) {
            return JsonResult.error("非法文件名");
        }
        String log = databaseService.getBackupLog(sqlFileName);
        return JsonResult.success(log);
    }

    /**
     * 删除备份文件
     */
    @ApiOperation(value = "删除备份文件")
    @DeleteMapping("/delete/{sqlFileName}")
    public JsonResult<Object> deleteBackup(@PathVariable String sqlFileName) {
        if (!isValidFileName(sqlFileName)) {
            return JsonResult.error("非法文件名");
        }
        return JsonResult.success(databaseService.deleteDbBackup(sqlFileName));
    }

    /**
     * 从已有备份文件恢复数据库
     */
    @ApiOperation(value = "从备份恢复数据库")
    @PostMapping("/restore/{sqlFileName}")
    public JsonResult<Object> restoreBackup(@PathVariable String sqlFileName) {
        if (!isValidFileName(sqlFileName)) {
            return JsonResult.error("非法文件名");
        }
        boolean result = databaseService.restoreMySQLDatabase(sqlFileName);
        if (result) {
            return JsonResult.success("数据库恢复成功");
        }
        return JsonResult.error("数据库恢复失败");
    }

    /**
     * 上传SQL文件恢复数据库
     */
    @ApiOperation(value = "上传SQL文件恢复数据库")
    @PostMapping("/upload-restore")
    public JsonResult<Object> uploadAndRestore(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return JsonResult.error("文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".sql")) {
            return JsonResult.error("只能上传.sql文件");
        }
        try {
            Path tempFile = Files.createTempFile("restore_", ".sql");
            file.transferTo(tempFile.toFile());
            boolean result = databaseService.restoreFromUploadedFile(tempFile.toString());
            if (result) {
                return JsonResult.success("数据库恢复成功");
            }
            return JsonResult.error("数据库恢复失败");
        } catch (Exception e) {
            return JsonResult.error("文件上传失败: " + e.getMessage());
        }
    }
}
