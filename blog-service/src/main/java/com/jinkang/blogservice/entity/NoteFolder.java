package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 笔记文件夹实体类
 * 用于存储笔记文件夹信息，支持多级嵌套
 * author: Jinking
 */
@Data
@Entity(name = "person_note_folder")
@Table(name = "person_note_folder")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class NoteFolder extends IDEntity {

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    /**
     * 文件夹名称
     */
    @Column(name = "folder_name", nullable = false, length = 100)
    private String folderName;

    /**
     * 父文件夹ID（0表示根目录）
     */
    @Column(name = "parent_id")
    private Integer parentId = 0;

    /**
     * 排序顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
