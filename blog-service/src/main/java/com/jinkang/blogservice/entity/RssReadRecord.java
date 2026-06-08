package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * RSS单篇文章阅读记录实体
 */
@Data
@Entity
@Table(name = "rss_read_record")
@EqualsAndHashCode(callSuper = true)
public class RssReadRecord extends IDEntity {

    @Column(name = "article_id", nullable = false)
    private Integer articleId;

    @Column(name = "source_id")
    private Integer sourceId;

    @Column(name = "source_name", length = 200)
    private String sourceName;

    @Column(name = "article_title", length = 1000)
    private String articleTitle;

    @Column(name = "read_duration_sec")
    private Integer readDurationSec;

    @Column(name = "scroll_percent")
    private Integer scrollPercent;

    @Column(name = "read_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime readTime;

    @Column(name = "create_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @PrePersist
    public void prePersist() {
        if (this.readTime == null) {
            this.readTime = LocalDateTime.now();
        }
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
    }
}
