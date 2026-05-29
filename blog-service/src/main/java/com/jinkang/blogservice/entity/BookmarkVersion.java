package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Data
@Entity(name = "bookmark_version")
@Table(name = "bookmark_version")
public class BookmarkVersion extends IDEntity {

    @Column(name = "version_no", nullable = false)
    private String versionNo;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "original_file_name")
    private String originalFileName;

    @Column(name = "upload_time")
    private LocalDateTime uploadTime;

    @Column(name = "total_count")
    private Integer totalCount;

    @Column(name = "parsed_count")
    private Integer parsedCount;

    @Column(name = "status", nullable = false)
    private String status;
}
