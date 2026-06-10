package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@Entity(name = "person_note_folder")
@Table(name = "person_note_folder")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class NoteFolder extends IDEntity {

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "folder_name", nullable = false, length = 100)
    private String folderName;

    @Column(name = "parent_id")
    private Integer parentId = 0;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
