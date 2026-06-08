package com.jinkang.blogservice.model;

import lombok.Data;

/**
 * RSS Feed元数据VO
 */
@Data
public class RssFeedMetaModel {

    private String feedTitle;
    private String feedLink;
    private String feedLanguage;
    private String lastBuildDate;
    private Integer entryCount;
}
