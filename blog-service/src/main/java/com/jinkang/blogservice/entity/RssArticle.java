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
 * RSS文章实体（解析后的Feed条目）
 */
@Data
@Entity(name = "rss_article")
@EqualsAndHashCode(callSuper = true)
public class RssArticle extends IDEntity {

    @Column(name = "source_id", nullable = false)
    private Integer sourceId;

    @Column(name = "source_name", length = 200)
    private String sourceName;

    @Column(name = "guid", nullable = false, unique = true, length = 1000)
    private String guid;

    @Column(name = "title", length = 1000)
    private String title;

    @Column(name = "link", length = 2048)
    private String link;

    @Column(name = "author", length = 200)
    private String author;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "content", columnDefinition = "MEDIUMTEXT")
    private String content;

    @Column(name = "thumbnail_url", length = 2048)
    private String thumbnailUrl;

    @Column(name = "published_at")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime publishedAt;

    @Column(name = "is_read")
    private Boolean isRead = false;

    @Column(name = "is_starred")
    private Boolean isStarred = false;
}
