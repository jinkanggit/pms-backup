package com.jinkang.blogservice.model;

import lombok.Data;

/**
 * RSS抓取结果VO
 */
@Data
public class RssFetchResultModel {

    private Integer httpStatus;
    private Long durationMs;
    private Integer newArticleCount;
    private Integer skippedCount;
    private String healthStatus;
    private String errorMessage;
}
