package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;

/**
 * RSS文件夹实体（支持多级嵌套）
 */
@Data
@Entity(name = "rss_folder")
@EqualsAndHashCode(callSuper = true)
public class RssFolder extends IDEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "parent_id")
    private Integer parentId;

    @Column(name = "sort_order")
    private Integer sortOrder;
}
