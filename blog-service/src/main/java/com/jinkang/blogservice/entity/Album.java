package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

/**
 * 相册实体类
 * 用于存储用户相册信息
 * author: Jinking
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_album")
@Table(name = "person_album")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Album extends IDEntity {

    /**
     * 相册名称
     */
    @Column(name = "album_name", nullable = false)
    private String albumName;

    /**
     * 相册封面图片路径
     */
    @Column(name = "album_photo_path", nullable = false)
    private String albumPhotoPath;

    /**
     * 相册描述
     */
    @Column(name = "description")
    private String description;

    /**
     * 创建者ID
     */
    @Column(name = "creator_id", nullable = false)
    private Integer creatorId;

    /**
     * 是否已删除（软删除标识）
     */
    @Column(name = "is_deleted")
    private Boolean isDeleted;

    /**
     * 照片数量（非数据库字段，用于查询结果展示）
     */
    @Transient
    private Long photoCount;
}
