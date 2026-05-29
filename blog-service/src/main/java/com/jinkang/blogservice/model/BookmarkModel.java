package com.jinkang.blogservice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BookmarkModel {

    private Integer id;

    private String url;

    private String title;

    private String aiDescription;

    private String folderPath;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime addTime;

    private Integer versionId;

    private String versionNo;

    private Boolean isActive;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastCheckedAt;

    private Integer httpStatus;

    private String checkError;

    private Boolean aiAnalyzed;

    private List<String> tags;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
