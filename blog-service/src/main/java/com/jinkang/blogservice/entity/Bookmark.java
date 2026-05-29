package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Data
@Entity(name = "bookmark")
@Table(name = "bookmark")
public class Bookmark extends IDEntity {

    @Column(name = "url", nullable = false, length = 2048)
    private String url;

    @Column(name = "title", length = 500)
    private String title;

    @Column(name = "ai_description", length = 500)
    private String aiDescription;

    @Column(name = "folder_path")
    private String folderPath;

    @Column(name = "add_time")
    private LocalDateTime addTime;

    @Column(name = "version_id")
    private Integer versionId;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "last_checked_at")
    private LocalDateTime lastCheckedAt;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "check_error", length = 500)
    private String checkError;

    @Column(name = "ai_analyzed")
    private Boolean aiAnalyzed;
}
