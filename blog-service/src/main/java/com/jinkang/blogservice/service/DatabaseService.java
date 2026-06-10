package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.DatabaseBackupModel;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public interface DatabaseService {

    /**
     * 备份数据库
     */
    boolean backupMySQLDatabase();

    /**
     * 异步备份数据库，通过consumer推送进度消息
     */
    void backupMySQLDatabaseAsync(java.util.function.Consumer<String> progressConsumer);

    PageResult<DatabaseBackupModel> getBackupPage(PageRequest pageRequest);

    boolean deleteDbBackup(String sqlFileName);

    /**
     * 获取备份日志
     */
    String getBackupLog(String sqlFileName);
}
