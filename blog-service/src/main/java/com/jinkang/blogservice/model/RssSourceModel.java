package com.jinkang.blogservice.model;

import lombok.Data;

/**
 * RSS订阅源VO
 */
@Data
public class RssSourceModel {

    private Integer id;
    private String name;
    private String feedUrl;
    private Integer folderId;
    private String folderName;
    private Integer fetchInterval;
    private String healthStatus;
    private String lastFetchTime;
    private Integer lastFetchStatus;
    private String lastErrorMessage;
    private Boolean enabled;
    private Long articleCount;
    private Long unreadCount;
    private String createTime;
    private String updateTime;
}
