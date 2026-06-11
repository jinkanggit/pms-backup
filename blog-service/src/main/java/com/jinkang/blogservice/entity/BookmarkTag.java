package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 书签标签关联实体类
 * 用于建立书签与标签的多对多关系
 * author: Jinking
 */
@Data
@Entity(name = "bookmark_tag")
@Table(name = "bookmark_tag")
public class BookmarkTag extends IDEntity {

    /**
     * 书签ID
     */
    @Column(name = "bookmark_id", nullable = false)
    private Integer bookmarkId;

    /**
     * 标签名称
     */
    @Column(name = "tag_name", nullable = false, length = 100)
    private String tagName;
}
