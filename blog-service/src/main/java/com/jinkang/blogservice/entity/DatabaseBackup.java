package com.jinkang.blogservice.entity;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

/**
 * 数据库备份
 * author: Jinking
 * create: 2024-01-18
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity(name = "person_databaseBackup")
public class DatabaseBackup extends AuditingEntity {


    @Id
    @Column(name = "sql_file_name")
    private String sqlFileName;

    /**
     * 保存地址
     */
    @Column(name = "save_addr")
    private String saveAddr;


}

