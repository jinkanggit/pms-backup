package com.jinkang.blogservice.query;

import lombok.Data;

/**
 * RSS订阅源查询条件
 */
@Data
public class RssSourceQuery {

    private Integer id;
    private String name;
    private String feedUrl;
    private Integer folderId;
    private Integer fetchInterval;
    private Boolean enabled;
    private String keyword;
    private String healthStatus;
}
