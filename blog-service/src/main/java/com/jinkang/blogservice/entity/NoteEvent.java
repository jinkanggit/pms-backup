package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 笔记事件关联实体类
 * 用于建立笔记与事件的关联关系
 * author: Jinking
 */
@Data
@Entity(name = "person_note_event")
@Table(name = "person_note_event")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class NoteEvent extends IDEntity {

    /**
     * 笔记ID
     */
    @Column(name = "note_id", nullable = false)
    private Integer noteId;

    /**
     * 事件ID
     */
    @Column(name = "event_id", nullable = false)
    private Integer eventId;
}
