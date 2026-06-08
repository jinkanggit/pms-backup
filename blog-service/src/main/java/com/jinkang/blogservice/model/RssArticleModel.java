package com.jinkang.blogservice.model;

import lombok.Data;

/**
 * RSS文章VO
 */
@Data
public class RssArticleModel {

    private Integer id;
    private Integer sourceId;
    private String sourceName;
    private String guid;
    private String title;
    private String link;
    private String author;
    private String summary;
    private String content;
    private String thumbnailUrl;
    private String publishedAt;
    private Boolean isRead;
    private Boolean isStarred;
    private String createTime;
}
