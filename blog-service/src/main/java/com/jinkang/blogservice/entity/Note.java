package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 笔记实体类
 * 用于存储用户笔记内容
 * author: Jinking
 */
@Data
@Entity(name = "person_note")
@Table(name = "person_note")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Note extends IDEntity {

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    /**
     * 笔记标题
     */
    @Column(nullable = false)
    private String title;

    /**
     * 笔记内容（Markdown格式）
     */
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    /**
     * 笔记内容（HTML格式）
     */
    @Column(name = "content_html", columnDefinition = "LONGTEXT")
    private String contentHtml;

    /**
     * 是否置顶
     */
    @Column(name = "is_pinned")
    private Boolean isPinned = false;

    /**
     * 是否已删除（软删除标识）
     */
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    /**
     * 所属文件夹ID
     */
    @Column(name = "folder_id")
    private Integer folderId;

    /**
     * 排序顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
