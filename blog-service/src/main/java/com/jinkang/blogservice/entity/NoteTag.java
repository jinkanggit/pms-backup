package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 笔记标签关联实体类
 * 用于建立笔记与标签的多对多关系
 * author: Jinking
 */
@Data
@Entity(name = "person_note_tag")
@Table(name = "person_note_tag")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class NoteTag extends IDEntity {

    /**
     * 笔记ID
     */
    @Column(name = "note_id", nullable = false)
    private Integer noteId;

    /**
     * 标签ID
     */
    @Column(name = "tag_id", nullable = false)
    private Integer tagId;
}
