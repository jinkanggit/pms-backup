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
 * 照片实体类
 * 用于存储照片详细信息
 * author: Jinking
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_photo")
@Table(name = "person_photo")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Photo extends IDEntity {

    /**
     * 照片名称
     */
    @Column(name = "photo_name", nullable = false)
    private String photoName;

    /**
     * 照片MD5名称（用于去重和存储）
     */
    @Column(name = "photo_md5_name", nullable = false)
    private String photoMd5Name;

    /**
     * 照片描述
     */
    @Column(name = "description")
    private String description;

    /**
     * 所属相册ID
     */
    @Column(name = "album_id", nullable = false)
    private Integer albumId;

    /**
     * 上传者ID
     */
    @Column(name = "uploader_id", nullable = false)
    private Integer uploaderId;

    /**
     * 上传时间
     */
    @Column(name = "upload_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadTime;

    /**
     * 拍摄时间
     */
    @Column(name = "shot_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shotTime;

    /**
     * 原始照片路径
     */
    @Column(name = "original_photo_path", nullable = false)
    private String originalPhotoPath;

    /**
     * 缩略图路径
     */
    @Column(name = "thumbnail_path", nullable = false)
    private String thumbnailPath;

    /**
     * 文件类型（如：image/jpeg）
     */
    @Column(name = "file_type")
    private String fileType;

    /**
     * 文件大小（字节）
     */
    @Column(name = "file_size")
    private Integer fileSize;

    /**
     * 照片宽度（像素）
     */
    @Column(name = "width")
    private Integer width;

    /**
     * 照片高度（像素）
     */
    @Column(name = "height")
    private Integer height;

    /**
     * 是否已删除（软删除标识）
     */
    @Column(name = "is_deleted")
    private Boolean isDeleted;
}
