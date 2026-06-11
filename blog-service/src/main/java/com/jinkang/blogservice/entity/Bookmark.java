package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 书签实体类
 * 用于存储用户收藏的网页书签信息
 * author: Jinking
 */
@Data
@Entity(name = "bookmark")
@Table(name = "bookmark")
public class Bookmark extends IDEntity {

    /**
     * 书签URL地址
     */
    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    /**
     * 书签标题
     */
    @Column(name = "title", length = 500)
    private String title;

    /**
     * AI生成的描述摘要
     */
    @Column(name = "ai_description", length = 500)
    private String aiDescription;

    /**
     * 文件夹路径（用于分类管理）
     */
    @Column(name = "folder_path")
    private String folderPath;

    /**
     * 添加时间
     */
    @Column(name = "add_time")
    private LocalDateTime addTime;

    /**
     * 导入版本ID（关联BookmarkVersion）
     */
    @Column(name = "version_id")
    private Integer versionId;

    /**
     * 是否活跃（链接是否有效）
     */
    @Column(name = "is_active")
    private Boolean isActive;

    /**
     * 最后检查时间
     */
    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;

    /**
     * HTTP状态码（检查时返回的状态）
     */
    @Column(name = "http_status")
    private Integer httpStatus;

    /**
     * 检查错误信息
     */
    @Column(name = "check_error", length = 500)
    private String checkError;

    /**
     * 是否已进行AI分析
     */
    @Column(name = "ai_analyzed")
    private Boolean aiAnalyzed;
}
