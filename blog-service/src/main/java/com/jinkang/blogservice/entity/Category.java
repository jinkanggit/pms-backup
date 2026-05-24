package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

/**
 * 博客分类
 * author: Jinking
 * create: 2024-01-08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_category")
public class Category extends AuditingEntity {

    /**
     * 主键id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    /**
     * 分类名称
     */
    @Column(name = "category_name")
    private String categoryName;

    /**
     * 父分类ID
     */
    @Column(name = "parent_category_id")
    private Integer parentCategoryId;

}

