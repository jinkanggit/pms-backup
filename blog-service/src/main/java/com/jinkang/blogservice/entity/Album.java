package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * 相册
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_album")
@Table(name = "person_album")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Album extends IDEntity {

    @Column(name = "album_name", nullable = false)
    private String albumName;

    @Column(name = "album_photo_path", nullable = false)
    private String albumPhotoPath;

    @Column(name = "description")
    private String description;

    @Column(name = "creator_id", nullable = false)
    private Integer creatorId;

    @Column(name = "is_deleted")
    private Boolean isDeleted;

    @Transient
    private Long photoCount;
}
