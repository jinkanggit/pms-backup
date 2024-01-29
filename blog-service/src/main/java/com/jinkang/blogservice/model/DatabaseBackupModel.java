package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.AuditingEntity;
import lombok.Data;

/**
 * 数据库备份
 * author: Jinking
 * create: 2024-01-18
 */
@Data
public class DatabaseBackupModel extends AuditingEntity {


    private String sqlFileName;

    /**
     * 保存地址
     */
    private String saveAddr;

}

