package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.DatabaseBackup;
import com.jinkang.blogservice.entity.QDatabaseBackup;
import com.jinkang.blogservice.model.DatabaseBackupModel;
import com.jinkang.blogservice.repository.DatabaseBackupRepository;
import com.jinkang.blogservice.service.DatabaseService;
import com.jinkang.blogservice.util.PageUtil;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import javax.transaction.Transactional;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class DatabaseServiceImpl implements DatabaseService {

    @Value("${spring.datasource.url}")
    private String databaseUrl;
    @Value("${spring.datasource.username}")
    private String user;
    @Value("${spring.datasource.password}")
    private String password;

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private DatabaseBackupRepository databaseBackupRepository;

    @Resource
    private DataSource dataSource;

    @Override
    @Transactional
    public boolean backupMySQLDatabase() {
        boolean result = false;
        try {
            String backupPath = getDataTimeStr() + "_backup_file.sql";
            // 构建备份命令
            String command = String.format("mysqldump -u %s -p%s %s -r %s",
                    user, password, databaseUrl, backupPath);

            // 执行备份命令
            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", command);
            Process process = processBuilder.start();

            // 等待备份完成
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                result = true;
                
                DatabaseBackup backup = new DatabaseBackup();
                backup.setSqlFileName(backupPath);
                backup.setSaveAddr(""); //todo 预留保存值OSS的地址
                databaseBackupRepository.save(backup);
                log.info("Backup completed successfully.");
            } else {
                log.error("Backup failed. Exit code: " + exitCode);
                printStream(process.getErrorStream());
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return result;
    }

    @Override
    public PageResult<DatabaseBackupModel> getBackupPage(PageRequest pageRequest) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QDatabaseBackup qDatabaseBackup = QDatabaseBackup.databaseBackup;

        List<DatabaseBackup> query = queryFactory.selectFrom(qDatabaseBackup)
                .limit(pageRequest.getPageSize())
                .offset(PageUtil.getOffset(pageRequest.getPageNumber(), pageRequest.getPageSize()))
                .orderBy(qDatabaseBackup.updateTime.desc()).fetch();
        long total = queryFactory.selectFrom(qDatabaseBackup).fetchCount();

        return new PageResult(query, pageRequest, total);
    }

    @Override
    @Transactional
    public boolean deleteDbBackup(String sqlFileName) {
        boolean result = true;
        try {
            databaseBackupRepository.deleteById(sqlFileName);
            // todo 删除OSS里面的文件
        } catch (Exception e) {
            result = false;
            log.error("数据库备份记录删除失败!", e);
        }

        return result;
    }

    private static void printStream(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.error(line);
            }
        }
    }

    private String getDataTimeStr() {
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 定义时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm_ss");
        // 格式化时间为字符串
        return now.format(formatter);
    }

    private void printDataSourceInfo() {
        try (Connection connection = dataSource.getConnection()) {
            // 获取数据库连接信息
            String url = connection.getMetaData().getURL();
            String username = connection.getMetaData().getUserName();

            // 解析数据库连接 URL，获取 host、port 等信息
            // 注意：实际解析过程可能因数据库类型而异，以下示例基于常见的 MySQL 数据库连接 URL
            String[] urlParts = url.split(":");
            String host = urlParts[2].substring(2); // assuming the URL is in the form jdbc:mysql://host:port/dbname

            System.out.println("Database URL: " + url);
            System.out.println("Username: " + username);
            System.out.println("Host: " + host);
            // 可以继续获取 port 等信息
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
