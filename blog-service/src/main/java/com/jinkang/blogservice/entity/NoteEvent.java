package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@Entity(name = "person_note_event")
@Table(name = "person_note_event")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class NoteEvent extends IDEntity {

    @Column(name = "note_id", nullable = false)
    private Integer noteId;

    @Column(name = "event_id", nullable = false)
    private Integer eventId;
}
