package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.DatabaseBackup;
import com.jinkang.blogservice.model.DatabaseBackupModel;
import com.jinkang.blogservice.repository.DatabaseBackupRepository;
import com.jinkang.blogservice.service.DatabaseService;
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

    private StringBuilder backupLogBuilder = new StringBuilder();

    @Override
    @Transactional
    public boolean backupMySQLDatabase() {
        backupLogBuilder = new StringBuilder();
        appendLog("========== 开始执行数据库备份 ==========");
        
        boolean result = false;
        try {
            String databaseName = extractDatabaseName(databaseUrl);
            if (databaseName == null) {
                appendLog("[步骤1失败] 无法从URL中提取数据库名: " + databaseUrl);
                saveLogToFile(getDataTimeStr());
                return false;
            }
            appendLog("[步骤1成功] 提取到数据库名: " + databaseName);

            String backupDir = "./backup";
            Path backupPath = Paths.get(backupDir);
            if (!Files.exists(backupPath)) {
                appendLog("备份目录不存在，正在创建: " + backupDir);
                Files.createDirectories(backupPath);
                appendLog("备份目录创建成功: " + backupDir);
            } else {
                appendLog("备份目录已存在: " + backupDir);
            }

            String timeStr = getDataTimeStr();
            String backupFileName = timeStr + "_backup_file.sql";
            String fullBackupPath = backupDir + "/" + backupFileName;
            appendLog("[步骤3成功] 备份文件路径: " + fullBackupPath);

            String mysqldumpPath = findMysqldumpPath();
            if (mysqldumpPath == null) {
                appendLog("[步骤4失败] 未找到mysqldump命令");
                saveLogToFile(timeStr);
                return false;
            }
            appendLog("[步骤4成功] 找到mysqldump: " + mysqldumpPath);

            String command = String.format("%s -u%s -p%s %s -r %s",
                    mysqldumpPath, user, password, databaseName, fullBackupPath);
            appendLog("[步骤5成功] 备份命令: " + command);

            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            String output = readStream(process.getInputStream());
            if (!output.isEmpty()) {
                appendLog("命令输出内容:\n" + output);
            } else {
                appendLog("命令无输出（通常表示执行成功）");
            }

            int exitCode = process.waitFor();
            appendLog("[步骤8完成] 命令退出码: " + exitCode);

            if (exitCode == 0) {
                File backupFile = new File(fullBackupPath);
                if (backupFile.exists()) {
                    long fileSize = backupFile.length();
                    appendLog("备份文件已生成: " + fullBackupPath);
                    appendLog("备份文件大小: " + fileSize + " 字节");

                    if (fileSize > 0) {
                        result = true;
                        
                        DatabaseBackup backup = new DatabaseBackup();
                        backup.setSqlFileName(backupFileName);
                        backup.setSaveAddr(fullBackupPath);
                        databaseBackupRepository.save(backup);
                        appendLog("[步骤10成功] 备份记录已保存到数据库");
                        
                        appendLog("========== 数据库备份成功 ==========");
                    } else {
                        appendLog("[步骤9失败] 备份文件为空");
                    }
                } else {
                    appendLog("[步骤9失败] 备份文件未生成: " + fullBackupPath);
                }
            } else {
                appendLog("[步骤9失败] 备份命令执行失败，退出码: " + exitCode);
                if (!output.isEmpty()) {
                    appendLog("错误输出:\n" + output);
                }
            }

        } catch (IOException e) {
            appendLog("========== 数据库备份异常 - IOException ==========");
            appendLog("异常信息: " + e.getMessage());
        } catch (InterruptedException e) {
            appendLog("========== 数据库备份异常 - InterruptedException ==========");
            appendLog("备份进程被中断");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            appendLog("========== 数据库备份异常 - 未知异常 ==========");
            appendLog("异常类型: " + e.getClass().getName());
            appendLog("异常信息: " + e.getMessage());
        }
        
        if (!result) {
            appendLog("========== 数据库备份失败 ==========");
        }
        
        saveLogToFile(getDataTimeStr());
        
        return result;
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
                    File file = new File(filePath);
                    if (file.exists()) {
                        file.delete();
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

    @Override
    @Transactional
    public boolean restoreMySQLDatabase(String sqlFileName) {
        String filePath = "./backup/" + sqlFileName;
        File file = new File(filePath);
        if (!file.exists()) {
            log.error("备份文件不存在: {}", filePath);
            return false;
        }
        // 恢复前自动备份
        log.info("恢复前自动备份...");
        backupMySQLDatabase();
        return executeRestore(filePath);
    }

    @Override
    @Transactional
    public boolean restoreFromUploadedFile(String tempFilePath) {
        File file = new File(tempFilePath);
        if (!file.exists()) {
            log.error("上传的SQL文件不存在: {}", tempFilePath);
            return false;
        }
        // 恢复前自动备份
        log.info("恢复前自动备份...");
        backupMySQLDatabase();
        boolean result = executeRestore(tempFilePath);
        // 恢复后删除临时文件
        file.delete();
        return result;
    }

    private boolean executeRestore(String sqlFilePath) {
        log.info("========== 开始执行数据库恢复 ==========");
        log.info("恢复文件路径: {}", sqlFilePath);
        try {
            String databaseName = extractDatabaseName(databaseUrl);
            if (databaseName == null) {
                log.error("无法从URL中提取数据库名: {}", databaseUrl);
                return false;
            }

            String mysqlPath = findMysqlPath();
            if (mysqlPath == null) {
                log.error("未找到mysql命令");
                return false;
            }
            log.info("找到mysql: {}", mysqlPath);

            String command = String.format("%s -u%s -p%s %s < %s",
                    mysqlPath, user, password, databaseName, sqlFilePath);
            log.info("执行恢复命令");

            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            String output = readStream(process.getInputStream());
            if (!output.isEmpty()) {
                log.info("命令输出: {}", output);
            }

            int exitCode = process.waitFor();
            log.info("恢复命令退出码: {}", exitCode);

            if (exitCode == 0) {
                log.info("========== 数据库恢复成功 ==========");
                return true;
            } else {
                log.error("========== 数据库恢复失败，退出码: {} ==========", exitCode);
                return false;
            }
        } catch (Exception e) {
            log.error("========== 数据库恢复异常 ==========", e);
            return false;
        }
    }

    private String findMysqlPath() {
        String[] possiblePaths = {
            "/usr/local/mysql/bin/mysql",
            "/usr/bin/mysql",
            "/usr/local/bin/mysql",
            "/opt/homebrew/bin/mysql",
            "mysql"
        };
        for (String path : possiblePaths) {
            if (path.equals("mysql")) {
                try {
                    ProcessBuilder pb = new ProcessBuilder("bash", "-c", "which mysql");
                    Process p = pb.start();
                    int exitCode = p.waitFor();
                    if (exitCode == 0) {
                        String output = readStream(p.getInputStream()).trim();
                        if (!output.isEmpty()) return output;
                    }
                } catch (Exception e) {
                    continue;
                }
            } else {
                File file = new File(path);
                if (file.exists() && file.canExecute()) return path;
            }
        }
        return null;
    }

    private void appendLog(String message) {
        backupLogBuilder.append(message).append("\n");
        log.info(message);
    }

    private void saveLogToFile(String timeStr) {
        String logFileName = timeStr + "_backup_log.txt";
        String logFilePath = "./backup/" + logFileName;
        
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(logFilePath), StandardCharsets.UTF_8))) {
            writer.write(backupLogBuilder.toString());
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