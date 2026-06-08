package com.jinkang.blogservice.query;

import lombok.Data;

/**
 * RSS文章查询条件
 */
@Data
public class RssArticleQuery {

    private Integer sourceId;
    private Integer folderId;
    private String keyword;
    private String contentKeyword;
    private String searchScope;
    private Boolean isRead;
    private Boolean isStarred;
    private String startDate;
    private String endDate;
    private String sortBy = "publishedAt";
}
