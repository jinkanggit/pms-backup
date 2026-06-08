package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 照片
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_photo")
@Table(name = "person_photo")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Photo extends IDEntity {

    @Column(name = "photo_name", nullable = false)
    private String photoName;

    @Column(name = "photo_md5_name", nullable = false)
    private String photoMd5Name;

    @Column(name = "description")
    private String description;

    @Column(name = "album_id", nullable = false)
    private Integer albumId;

    @Column(name = "uploader_id", nullable = false)
    private Integer uploaderId;

    @Column(name = "upload_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;

    @Column(name = "shot_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shotTime;

    @Column(name = "original_photo_path", nullable = false)
    private String originalPhotoPath;

    @Column(name = "thumbnail_path", nullable = false)
    private String thumbnailPath;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_size")
    private Integer fileSize;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "is_deleted")
    private Boolean isDeleted;
}
