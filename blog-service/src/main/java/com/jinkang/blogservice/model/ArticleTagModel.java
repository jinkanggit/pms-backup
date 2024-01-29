package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.IDEntity;
import lombok.Builder;
import lombok.Data;

/**
 * 博客标签
 * author: Jinking
 * create: 2024-01-09
 */
@Data
@Builder
public class ArticleTagModel extends IDEntity {

    private Integer ArticleId;

    private Integer TagId;

}

