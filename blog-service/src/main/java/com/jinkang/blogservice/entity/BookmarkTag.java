package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@Entity(name = "bookmark_tag")
@Table(name = "bookmark_tag")
public class BookmarkTag extends IDEntity {

    @Column(name = "bookmark_id", nullable = false)
    private Integer bookmarkId;

    @Column(name = "tag_name", nullable = false, length = 100)
    private String tagName;
}
