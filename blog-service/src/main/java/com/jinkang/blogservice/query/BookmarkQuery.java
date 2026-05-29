package com.jinkang.blogservice.query;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class BookmarkQuery {

    private Integer id;

    private String keyword;

    private String tag;

    private String folderPath;

    private Boolean isActive;

    private Boolean aiAnalyzed;

    private Integer versionId;

    private String url;

    private String title;

    private String aiDescription;

    private List<String> tags;
}
