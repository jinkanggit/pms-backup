package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import java.time.LocalDateTime;

/**
 * RSS订阅源实体
 */
@Data
@Entity(name = "rss_source")
@EqualsAndHashCode(callSuper = true)
public class RssSource extends IDEntity {

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "feed_url", nullable = false, unique = true, length = 2048)
    private String feedUrl;

    @Column(name = "folder_id")
    private Integer folderId;

    @Column(name = "fetch_interval")
    private Integer fetchInterval = 60;

    @Column(name = "health_status", length = 20)
    private String healthStatus = "NORMAL";

    @Column(name = "etag", length = 500)
    private String etag;

    @Column(name = "last_modified", length = 200)
    private String lastModified;

    @Column(name = "last_fetch_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastFetchTime;

    @Column(name = "last_fetch_status")
    private Integer lastFetchStatus;

    @Column(name = "last_error_message", length = 1000)
    private String lastErrorMessage;

    @Column(name = "enabled")
    private Boolean enabled = true;
}
