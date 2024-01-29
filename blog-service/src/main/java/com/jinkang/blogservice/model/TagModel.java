package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.IDEntity;
import lombok.Data;

/**
 * 博客标签
 * author: Jinking
 * create: 2024-01-09
 */
@Data
public class TagModel extends IDEntity {

    /**
     * 标签名称
     */
    private String tagName;

}

