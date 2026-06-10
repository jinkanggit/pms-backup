package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@Entity(name = "person_note")
@Table(name = "person_note")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Note extends IDEntity {

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "LONGTEXT")
    private String content;

    @Column(name = "content_html", columnDefinition = "LONGTEXT")
    private String contentHtml;

    @Column(name = "is_pinned")
    private Boolean isPinned = false;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "folder_id")
    private Integer folderId;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
