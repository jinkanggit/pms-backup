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

    PageResult<DatabaseBackupModel> getBackupPage(PageRequest pageRequest);

    boolean deleteDbBackup(String sqlFileName);

    /**
     * 获取备份日志
     */
    String getBackupLog(String sqlFileName);

    /**
     * 从已有备份文件恢复数据库
     */
    boolean restoreMySQLDatabase(String sqlFileName);

    /**
     * 从上传的SQL文件恢复数据库
     */
    boolean restoreFromUploadedFile(String tempFilePath);
}
