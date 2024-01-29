package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;

@Data
@Entity(name = "person_article_tag")
public class ArticleTagEntity extends IDEntity {

    /**
     * 标签ID
     */
    @Column(name = "tag_id")
    private Integer tagId;

    /**
     * 文章ID
     */
    @Column(name = "article_id")
    private Integer articleId;
}
