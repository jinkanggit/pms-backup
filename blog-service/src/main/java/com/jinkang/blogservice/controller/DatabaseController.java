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
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.jinkang.blogservice.entity.DatabaseBackup;
import com.jinkang.blogservice.repository.DatabaseBackupRepository;
import com.jinkang.blogservice.service.QiniuOssService;
import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.Valid;
import java.io.File;
import java.net.URI;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 数据库相关操作
 */

@Api(tags = "数据库管理")
@RestController
@RequestMapping("/database")
public class DatabaseController {

    @Autowired
    DatabaseService databaseService;

    @Autowired
    DatabaseBackupRepository databaseBackupRepository;

    @Autowired
    QiniuOssService qiniuOssService;

    private final ExecutorService backupExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "backup-sse-thread");
        t.setDaemon(true);
        return t;
    });

    /**
     * 数据库备份（SSE流式推送进度）
     */
    @ApiOperation(value = "数据库备份（SSE进度推送）")
    @GetMapping(value = "/backup/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter backupStream() {
        SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时

        backupExecutor.execute(() -> {
            try {
                databaseService.backupMySQLDatabaseAsync(message -> {
                    try {
                        emitter.send(SseEmitter.event().data(message));
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                });
                emitter.complete();
            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event().data(
                        "{\"step\":\"error\",\"message\":\"备份异常: " + e.getMessage() + "\",\"progress\":0}"));
                } catch (Exception ignored) {}
                emitter.completeWithError(e);
            }
        });

        emitter.onTimeout(() -> emitter.complete());
        emitter.onError(e -> emitter.complete());

        return emitter;
    }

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
     * 如果备份文件在OSS中，重定向到签名URL；如果在本地，直接返回文件
     */
    @ApiOperation(value = "下载备份文件")
    @GetMapping("/download/{sqlFileName}")
    public ResponseEntity<Resource> downloadBackup(@PathVariable String sqlFileName) {
        if (!isValidFileName(sqlFileName)) {
            return ResponseEntity.badRequest().build();
        }

        // 查询备份记录获取保存地址
        DatabaseBackup backup = databaseBackupRepository.findById(sqlFileName).orElse(null);
        if (backup != null && backup.getSaveAddr() != null
                && (backup.getSaveAddr().startsWith("http://") || backup.getSaveAddr().startsWith("https://"))) {
            // OSS文件，重定向到签名URL
            String signedUrl = qiniuOssService.signUrl(backup.getSaveAddr());
            return ResponseEntity.status(302).location(URI.create(signedUrl)).build();
        }

        // 本地文件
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

}
