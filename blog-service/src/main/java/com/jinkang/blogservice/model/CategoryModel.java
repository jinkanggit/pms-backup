package com.jinkang.blogservice.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 博客分类
 * author: Jinking
 * create: 2024-01-08
 */
@Data
public class CategoryModel {

    /**
     * 主键id
     */
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 父分类ID
     */
    private Integer parentCategoryId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}

