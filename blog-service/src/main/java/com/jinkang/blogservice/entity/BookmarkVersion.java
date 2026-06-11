package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 书签版本实体类
 * 用于记录书签导入的历史版本信息
 * author: Jinking
 */
@Data
@Entity(name = "bookmark_version")
@Table(name = "bookmark_version")
public class BookmarkVersion extends IDEntity {

    /**
     * 版本号
     */
    @Column(name = "version_no", nullable = false)
    private String versionNo;

    /**
     * 导入文件路径
     */
    @Column(name = "file_path")
    private String filePath;

    /**
     * 原始文件名
     */
    @Column(name = "original_file_name")
    private String originalFileName;

    /**
     * 上传时间
     */
    @Column(name = "upload_time")
    private LocalDateTime uploadTime;

    /**
     * 总记录数
     */
    @Column(name = "total_count")
    private Integer totalCount;

    /**
     * 已解析数量
     */
    @Column(name = "parsed_count")
    private Integer parsedCount;

    /**
     * 状态（如：pending、completed、failed）
     */
    @Column(name = "status", nullable = false)
    private String status;
}
