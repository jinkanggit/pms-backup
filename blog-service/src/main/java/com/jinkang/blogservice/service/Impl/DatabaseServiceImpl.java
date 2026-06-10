package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.DatabaseBackup;
import com.jinkang.blogservice.model.DatabaseBackupModel;
import com.jinkang.blogservice.repository.DatabaseBackupRepository;
import com.jinkang.blogservice.service.DatabaseService;
import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.service.SystemConfigService;
import com.jinkang.blogservice.util.PageUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

@Service
public class DatabaseServiceImpl implements DatabaseService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseServiceImpl.class);

    @Value("${spring.datasource.url}")
    private String databaseUrl;
    @Value("${spring.datasource.username}")
    private String user;
    @Value("${spring.datasource.password}")
    private String password;

    @Resource
    private DatabaseBackupRepository databaseBackupRepository;

    @Resource
    private QiniuOssService qiniuOssService;

    @Resource
    private SystemConfigService systemConfigService;

    @Override
    @Transactional
    public boolean backupMySQLDatabase() {
        StringBuilder backupLogBuilder = new StringBuilder();
        appendLog(backupLogBuilder, "========== 开始执行数据库备份 ==========");
        
        boolean result = false;
        String timeStr = getDataTimeStr();
        try {
            String databaseName = extractDatabaseName(databaseUrl);
            if (databaseName == null) {
                appendLog(backupLogBuilder, "[步骤1失败] 无法从URL中提取数据库名: " + databaseUrl);
                saveLogToFile(backupLogBuilder, timeStr);
                return false;
            }
            appendLog(backupLogBuilder, "[步骤1成功] 提取到数据库名: " + databaseName);

            String backupDir = "./backup";
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                appendLog(backupLogBuilder, "备份目录不存在，正在创建: " + backupDir);
                Files.createDirectories(backupPath);
                appendLog(backupLogBuilder, "备份目录创建成功: " + backupDir);
            } else {
                appendLog(backupLogBuilder, "备份目录已存在: " + backupDir);
            }

            String backupFileName = timeStr + "_backup_file.sql";
            String fullBackupPath = backupDir + "/" + backupFileName;
            appendLog(backupLogBuilder, "[步骤3成功] 备份文件路径: " + fullBackupPath);

            String mysqldumpPath = findMysqldumpPath();
            if (mysqldumpPath == null) {
                appendLog(backupLogBuilder, "[步骤4失败] 未找到mysqldump命令");
                saveLogToFile(backupLogBuilder, timeStr);
                return false;
            }
            appendLog(backupLogBuilder, "[步骤4成功] 找到mysqldump: " + mysqldumpPath);

            String command = String.format("%s -u%s -p%s %s -r %s",
                    mysqldumpPath, user, password, databaseName, fullBackupPath);
            appendLog(backupLogBuilder, "[步骤5成功] 备份命令: " + command.replaceAll("-p\\S+", "-p****"));

            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            String output = readStream(process.getInputStream());
            if (!output.isEmpty()) {
                appendLog(backupLogBuilder, "命令输出内容:\n" + output);
            } else {
                appendLog(backupLogBuilder, "命令无输出（通常表示执行成功）");
            }

            int exitCode = process.waitFor();
            appendLog(backupLogBuilder, "[步骤8完成] 命令退出码: " + exitCode);

            if (exitCode == 0) {
                File backupFile = new File(fullBackupPath);
                if (backupFile.exists()) {
                    long fileSize = backupFile.length();
                    appendLog(backupLogBuilder, "备份文件已生成: " + fullBackupPath);
                    appendLog(backupLogBuilder, "备份文件大小: " + fileSize + " 字节");

                    if (fileSize > 0) {
                        result = true;
                        
                        // 检查是否启用OSS备份
                        boolean ossBackupEnabled = "true".equalsIgnoreCase(systemConfigService.getConfigValue("oss.qiniu.backupEnabled"));
                        appendLog(backupLogBuilder, "[OSS配置检查] oss.qiniu.backupEnabled = " + systemConfigService.getConfigValue("oss.qiniu.backupEnabled") + ", 解析结果: " + ossBackupEnabled);
                        String saveAddr = fullBackupPath;
                        if (ossBackupEnabled) {
                            boolean ossEnabled = qiniuOssService.isEnabled();
                            appendLog(backupLogBuilder, "[OSS配置检查] qiniuOssService.isEnabled() = " + ossEnabled);
                            if (ossEnabled) {
                                try {
                                    byte[] fileBytes = Files.readAllBytes(Paths.get(fullBackupPath));
                                    appendLog(backupLogBuilder, "[OSS上传中] 开始上传备份文件到OSS, 文件大小: " + fileBytes.length + " 字节, OSS路径: database-backup/" + backupFileName);
                                    String ossUrl = qiniuOssService.upload(fileBytes, backupFileName, "database-backup/");
                                    saveAddr = ossUrl;
                                    appendLog(backupLogBuilder, "[OSS上传成功] 备份文件已上传到OSS: " + ossUrl);
                                    // 上传成功后删除本地文件
                                    Files.deleteIfExists(Paths.get(fullBackupPath));
                                    appendLog(backupLogBuilder, "[本地文件清理] 已删除本地备份文件: " + fullBackupPath);
                                } catch (Exception e) {
                                    appendLog(backupLogBuilder, "[OSS上传失败] 将保留本地备份: " + e.getMessage());
                                    log.error("OSS上传异常详情", e);
                                }
                            } else {
                                appendLog(backupLogBuilder, "[OSS备份跳过] OSS备份开关已开启，但七牛云OSS服务未启用或配置不完整（需在系统配置中开启oss.qiniu.enabled并配置AccessKey/SecretKey/Bucket/Domain），备份文件将保留在本地");
                            }
                        } else {
                            appendLog(backupLogBuilder, "[OSS备份跳过] OSS备份开关未开启，备份文件将保留在本地");
                        }
                        
                        DatabaseBackup backup = new DatabaseBackup();
                        backup.setSqlFileName(backupFileName);
                        backup.setSaveAddr(saveAddr);
                        databaseBackupRepository.save(backup);
                        appendLog(backupLogBuilder, "[步骤10成功] 备份记录已保存到数据库");
                        
                        appendLog(backupLogBuilder, "========== 数据库备份成功 ==========");
                    } else {
                        appendLog(backupLogBuilder, "[步骤9失败] 备份文件为空");
                    }
                } else {
                    appendLog(backupLogBuilder, "[步骤9失败] 备份文件未生成: " + fullBackupPath);
                }
            } else {
                appendLog(backupLogBuilder, "[步骤9失败] 备份命令执行失败，退出码: " + exitCode);
                if (!output.isEmpty()) {
                    appendLog(backupLogBuilder, "错误输出:\n" + output);
                }
            }

        } catch (IOException e) {
            appendLog(backupLogBuilder, "========== 数据库备份异常 - IOException ==========");
            appendLog(backupLogBuilder, "异常信息: " + e.getMessage());
        } catch (InterruptedException e) {
            appendLog(backupLogBuilder, "========== 数据库备份异常 - InterruptedException ==========");
            appendLog(backupLogBuilder, "备份进程被中断");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            appendLog(backupLogBuilder, "========== 数据库备份异常 - 未知异常 ==========");
            appendLog(backupLogBuilder, "异常类型: " + e.getClass().getName());
            appendLog(backupLogBuilder, "异常信息: " + e.getMessage());
        }
        
        if (!result) {
            appendLog(backupLogBuilder, "========== 数据库备份失败 ==========");
        }
        
        saveLogToFile(backupLogBuilder, timeStr);

        return result;
    }

    @Override
    public void backupMySQLDatabaseAsync(Consumer<String> progressConsumer) {
        StringBuilder backupLogBuilder = new StringBuilder();
        AtomicInteger currentProgress = new AtomicInteger(5);
        appendLogWithProgress(backupLogBuilder, "========== 开始执行数据库备份 ==========", progressConsumer, "start", 5);

        String timeStr = getDataTimeStr();
        try {
            String databaseName = extractDatabaseName(databaseUrl);
            if (databaseName == null) {
                appendLogWithProgress(backupLogBuilder, "[步骤1失败] 无法从URL中提取数据库名: " + databaseUrl, progressConsumer, "error", currentProgress.get());
                saveLogToFile(backupLogBuilder, timeStr);
                return;
            }
            currentProgress.set(10);
            appendLogWithProgress(backupLogBuilder, "[步骤1成功] 提取到数据库名: " + databaseName, progressConsumer, "extract_db", 10);

            String backupDir = "./backup";
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                appendLogWithProgress(backupLogBuilder, "备份目录不存在，正在创建: " + backupDir, progressConsumer, "create_dir", 15);
                Files.createDirectories(backupPath);
                appendLogWithProgress(backupLogBuilder, "备份目录创建成功: " + backupDir, progressConsumer, "create_dir", 15);
            } else {
                appendLogWithProgress(backupLogBuilder, "备份目录已存在: " + backupDir, progressConsumer, "create_dir", 15);
            }

            String backupFileName = timeStr + "_backup_file.sql";
            String fullBackupPath = backupDir + "/" + backupFileName;
            appendLogWithProgress(backupLogBuilder, "[步骤3成功] 备份文件路径: " + fullBackupPath, progressConsumer, "create_dir", 15);

            String mysqldumpPath = findMysqldumpPath();
            if (mysqldumpPath == null) {
                appendLogWithProgress(backupLogBuilder, "[步骤4失败] 未找到mysqldump命令", progressConsumer, "error", currentProgress.get());
                saveLogToFile(backupLogBuilder, timeStr);
                return;
            }
            currentProgress.set(20);
            appendLogWithProgress(backupLogBuilder, "[步骤4成功] 找到mysqldump: " + mysqldumpPath, progressConsumer, "find_mysqldump", 20);

            String command = String.format("%s -u%s -p%s %s -r %s",
                    mysqldumpPath, user, password, databaseName, fullBackupPath);
            appendLogWithProgress(backupLogBuilder, "[步骤5成功] 备份命令: " + command.replaceAll("-p\\S+", "-p****"), progressConsumer, "find_mysqldump", 20);

            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // 启动监控线程，每隔2秒检查备份文件大小并推送进度
            AtomicBoolean dumping = new AtomicBoolean(true);
            Thread monitorThread = new Thread(() -> {
                long lastSize = 0;
                int dumpProgress = 30;
                while (dumping.get()) {
                    try {
                        Thread.sleep(2000);
                        File backupFile = new File(fullBackupPath);
                        if (backupFile.exists()) {
                            long fileSize = backupFile.length();
                            long sizeMB = fileSize / (1024 * 1024);
                            if (fileSize > lastSize) {
                                lastSize = fileSize;
                                // 根据文件增长估算进度，从30到80
                                dumpProgress = Math.min(dumpProgress + 5, 80);
                                currentProgress.set(dumpProgress);
                                String msg = "正在导出数据... 文件大小: " + sizeMB + " MB";
                                appendLogWithProgress(backupLogBuilder, msg, progressConsumer, "dumping", dumpProgress);
                            }
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });
            monitorThread.setDaemon(true);
            monitorThread.start();

            String output = readStream(process.getInputStream());
            if (!output.isEmpty()) {
                appendLogWithProgress(backupLogBuilder, "命令输出内容:\n" + output, progressConsumer, "dumping", currentProgress.get());
            } else {
                appendLogWithProgress(backupLogBuilder, "命令无输出（通常表示执行成功）", progressConsumer, "dumping", currentProgress.get());
            }

            int exitCode = process.waitFor();
            dumping.set(false);
            monitorThread.join(3000);

            if (exitCode == 0) {
                currentProgress.set(80);
                appendLogWithProgress(backupLogBuilder, "[步骤8完成] 命令退出码: " + exitCode, progressConsumer, "dump_done", 80);

                File backupFile = new File(fullBackupPath);
                if (backupFile.exists()) {
                    long fileSize = backupFile.length();
                    appendLogWithProgress(backupLogBuilder, "备份文件已生成: " + fullBackupPath, progressConsumer, "dump_done", 80);
                    appendLogWithProgress(backupLogBuilder, "备份文件大小: " + fileSize + " 字节", progressConsumer, "dump_done", 80);

                    if (fileSize > 0) {
                        // 检查是否启用OSS备份
                        boolean ossBackupEnabled = "true".equalsIgnoreCase(systemConfigService.getConfigValue("oss.qiniu.backupEnabled"));
                        appendLogWithProgress(backupLogBuilder, "[OSS配置检查] oss.qiniu.backupEnabled = " + systemConfigService.getConfigValue("oss.qiniu.backupEnabled") + ", 解析结果: " + ossBackupEnabled, progressConsumer, "dump_done", 80);
                        String saveAddr = fullBackupPath;
                        if (ossBackupEnabled) {
                            boolean ossEnabled = qiniuOssService.isEnabled();
                            appendLogWithProgress(backupLogBuilder, "[OSS配置检查] qiniuOssService.isEnabled() = " + ossEnabled, progressConsumer, "dump_done", 80);
                            if (ossEnabled) {
                                try {
                                    currentProgress.set(85);
                                    byte[] fileBytes = Files.readAllBytes(Paths.get(fullBackupPath));
                                    appendLogWithProgress(backupLogBuilder, "[OSS上传中] 开始上传备份文件到OSS, 文件大小: " + fileBytes.length + " 字节, OSS路径: database-backup/" + backupFileName, progressConsumer, "oss_uploading", 85);
                                    String ossUrl = qiniuOssService.upload(fileBytes, backupFileName, "database-backup/");
                                    saveAddr = ossUrl;
                                    currentProgress.set(95);
                                    appendLogWithProgress(backupLogBuilder, "[OSS上传成功] 备份文件已上传到OSS: " + ossUrl, progressConsumer, "oss_done", 95);
                                    // 上传成功后删除本地文件
                                    Files.deleteIfExists(Paths.get(fullBackupPath));
                                    appendLogWithProgress(backupLogBuilder, "[本地文件清理] 已删除本地备份文件: " + fullBackupPath, progressConsumer, "oss_done", 95);
                                } catch (Exception e) {
                                    appendLogWithProgress(backupLogBuilder, "[OSS上传失败] 将保留本地备份: " + e.getMessage(), progressConsumer, "error", currentProgress.get());
                                    log.error("OSS上传异常详情", e);
                                }
                            } else {
                                appendLogWithProgress(backupLogBuilder, "[OSS备份跳过] OSS备份开关已开启，但七牛云OSS服务未启用或配置不完整（需在系统配置中开启oss.qiniu.enabled并配置AccessKey/SecretKey/Bucket/Domain），备份文件将保留在本地", progressConsumer, "dump_done", 80);
                            }
                        } else {
                            appendLogWithProgress(backupLogBuilder, "[OSS备份跳过] OSS备份开关未开启，备份文件将保留在本地", progressConsumer, "dump_done", 80);
                        }

                        DatabaseBackup backup = new DatabaseBackup();
                        backup.setSqlFileName(backupFileName);
                        backup.setSaveAddr(saveAddr);
                        databaseBackupRepository.save(backup);
                        appendLogWithProgress(backupLogBuilder, "[步骤10成功] 备份记录已保存到数据库", progressConsumer, "complete", 100);
                        appendLogWithProgress(backupLogBuilder, "========== 数据库备份成功 ==========", progressConsumer, "complete", 100);
                    } else {
                        appendLogWithProgress(backupLogBuilder, "[步骤9失败] 备份文件为空", progressConsumer, "error", currentProgress.get());
                    }
                } else {
                    appendLogWithProgress(backupLogBuilder, "[步骤9失败] 备份文件未生成: " + fullBackupPath, progressConsumer, "error", currentProgress.get());
                }
            } else {
                appendLogWithProgress(backupLogBuilder, "[步骤9失败] 备份命令执行失败，退出码: " + exitCode, progressConsumer, "error", currentProgress.get());
                if (!output.isEmpty()) {
                    appendLogWithProgress(backupLogBuilder, "错误输出:\n" + output, progressConsumer, "error", currentProgress.get());
                }
            }

        } catch (IOException e) {
            appendLogWithProgress(backupLogBuilder, "========== 数据库备份异常 - IOException ==========", progressConsumer, "error", currentProgress.get());
            appendLogWithProgress(backupLogBuilder, "异常信息: " + e.getMessage(), progressConsumer, "error", currentProgress.get());
        } catch (InterruptedException e) {
            appendLogWithProgress(backupLogBuilder, "========== 数据库备份异常 - InterruptedException ==========", progressConsumer, "error", currentProgress.get());
            appendLogWithProgress(backupLogBuilder, "备份进程被中断", progressConsumer, "error", currentProgress.get());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            appendLogWithProgress(backupLogBuilder, "========== 数据库备份异常 - 未知异常 ==========", progressConsumer, "error", currentProgress.get());
            appendLogWithProgress(backupLogBuilder, "异常类型: " + e.getClass().getName(), progressConsumer, "error", currentProgress.get());
            appendLogWithProgress(backupLogBuilder, "异常信息: " + e.getMessage(), progressConsumer, "error", currentProgress.get());
        }

        saveLogToFile(backupLogBuilder, timeStr);
    }

    @Override
    public PageResult<DatabaseBackupModel> getBackupPage(PageRequest pageRequest) {
        List<DatabaseBackup> allBackups = databaseBackupRepository.findAll();
        List<DatabaseBackup> query = new ArrayList<>();
        int offset = PageUtil.getOffset((int) pageRequest.getPageNumber(), (int) pageRequest.getPageSize()).intValue();
        int limit = pageRequest.getPageSize();
        
        for (int i = offset; i < Math.min(offset + limit, allBackups.size()); i++) {
            query.add(allBackups.get(i));
        }
        
        long total = allBackups.size();
        return new PageResult(query, pageRequest, total);
    }

    @Override
    @Transactional
    public boolean deleteDbBackup(String sqlFileName) {
        log.info("========== 开始删除数据库备份 ==========");
        log.info("待删除的备份文件名: {}", sqlFileName);
        boolean result = true;
        try {
            DatabaseBackup backup = databaseBackupRepository.findById(sqlFileName).orElse(null);
            if (backup != null) {
                String filePath = backup.getSaveAddr();
                if (filePath != null && !filePath.isEmpty()) {
                    if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
                        // OSS文件，从OSS删除
                        try {
                            qiniuOssService.delete(filePath);
                            log.info("OSS备份文件已删除: {}", filePath);
                        } catch (Exception e) {
                            log.error("OSS备份文件删除失败: {}", e.getMessage());
                        }
                    } else {
                        // 本地文件
                        File file = new File(filePath);
                        if (file.exists()) {
                            file.delete();
                        }
                    }
                }
                
                String logFileName = sqlFileName.replace("_backup_file.sql", "_backup_log.txt");
                String logFilePath = "./backup/" + logFileName;
                File logFile = new File(logFilePath);
                if (logFile.exists()) {
                    logFile.delete();
                }
                
                databaseBackupRepository.deleteById(sqlFileName);
            }
            log.info("========== 删除数据库备份成功 ==========");
        } catch (Exception e) {
            result = false;
            log.error("========== 删除数据库备份失败 ==========");
            log.error("异常信息: {}", e.getMessage());
        }
        return result;
    }

    @Override
    public String getBackupLog(String sqlFileName) {
        String logFileName = sqlFileName.replace("_backup_file.sql", "_backup_log.txt");
        String logFilePath = "./backup/" + logFileName;
        File logFile = new File(logFilePath);
        
        if (!logFile.exists()) {
            log.warn("日志文件不存在: {}", logFilePath);
            return "日志文件不存在";
        }
        
        try {
            return new String(Files.readAllBytes(Paths.get(logFilePath)), StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("读取日志文件失败: {}", e.getMessage());
            return "读取日志失败: " + e.getMessage();
        }
    }

    private void appendLog(StringBuilder logBuilder, String message) {
        logBuilder.append(message).append("\n");
        log.info(message);
    }

    private void appendLogWithProgress(StringBuilder logBuilder, String message, Consumer<String> progressConsumer, String step, int progress) {
        logBuilder.append(message).append("\n");
        log.info(message);
        String json = "{\"step\":\"" + step + "\",\"message\":\"" + escapeJson(message) + "\",\"progress\":" + progress + "}";
        progressConsumer.accept(json);
    }

    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    private void saveLogToFile(StringBuilder logBuilder, String timeStr) {
        String logFileName = timeStr + "_backup_log.txt";
        String logFilePath = "./backup/" + logFileName;
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(logFilePath), StandardCharsets.UTF_8))) {
            writer.write(logBuilder.toString());
            log.info("备份日志已保存: {}", logFilePath);
        } catch (IOException e) {
            log.error("保存备份日志失败: {}", e.getMessage());
        }
    }

    private String extractDatabaseName(String jdbcUrl) {
        if (jdbcUrl == null) {
            return null;
        }
        if (!jdbcUrl.startsWith("jdbc:mysql:")) {
            return null;
        }
        
        String[] parts = jdbcUrl.split("/");
        if (parts.length >= 4) {
            String dbPart = parts[3];
            if (dbPart.contains("?")) {
                dbPart = dbPart.substring(0, dbPart.indexOf("?"));
            }
            return dbPart;
        }
        return null;
    }

    private String findMysqldumpPath() {
        String[] possiblePaths = {
            "/usr/local/mysql/bin/mysqldump",
            "/usr/bin/mysqldump",
            "/usr/local/bin/mysqldump",
            "/opt/homebrew/bin/mysqldump",
            "mysqldump"
        };

        for (String path : possiblePaths) {
            if (path.equals("mysqldump")) {
                try {
                    ProcessBuilder pb = new ProcessBuilder("bash", "-c", "which mysqldump");
                    Process p = pb.start();
                    int exitCode = p.waitFor();
                    if (exitCode == 0) {
                        String output = readStream(p.getInputStream()).trim();
                        if (!output.isEmpty()) {
                            return output;
                        }
                    }
                } catch (Exception e) {
                    continue;
                }
            } else {
                File file = new File(path);
                if (file.exists() && file.canExecute()) {
                    return path;
                }
            }
        }
        return null;
    }

    private String readStream(InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private String getDataTimeStr() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm_ss");
        return now.format(formatter);
    }
}
