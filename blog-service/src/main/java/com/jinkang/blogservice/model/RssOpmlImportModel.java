package com.jinkang.blogservice.model;

import lombok.Data;

import java.util.List;

/**
 * OPML导入结果VO
 */
@Data
public class RssOpmlImportModel {

    private Integer totalCount;
    private Integer createdCount;
    private Integer duplicateCount;
    private List<String> failedUrls;
}
