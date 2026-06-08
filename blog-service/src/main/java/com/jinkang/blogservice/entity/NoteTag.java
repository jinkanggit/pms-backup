package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@Entity(name = "person_note_tag")
@Table(name = "person_note_tag")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class NoteTag extends IDEntity {

    @Column(name = "note_id", nullable = false)
    private Integer noteId;

    @Column(name = "tag_id", nullable = false)
    private Integer tagId;
}
