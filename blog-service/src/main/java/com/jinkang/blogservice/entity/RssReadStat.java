package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * RSS阅读统计实体
 */
@Data
@Entity
@Table(name = "rss_read_stat")
@EqualsAndHashCode(callSuper = true)
public class RssReadStat extends IDEntity {

    @Column(name = "stat_date", nullable = false, unique = true)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    private LocalDate statDate;

    @Column(name = "total_read", nullable = false)
    private Integer totalRead = 0;

    @Column(name = "unique_articles", nullable = false)
    private Integer uniqueArticles = 0;

    @Column(name = "unique_sources", nullable = false)
    private Integer uniqueSources = 0;

    @Column(name = "avg_read_time_sec")
    private Integer avgReadTimeSec;

    @Column(name = "total_read_time_sec")
    private Long totalReadTimeSec = 0L;

    @Column(name = "create_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
        if (this.updateTime == null) {
            this.updateTime = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
