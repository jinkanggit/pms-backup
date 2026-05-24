package com.jinkang.blogservice.dto;

import lombok.Data;

import java.util.List;

/**
 * 分类树形结构DTO
 * author: Jinking
 * create: 2024-05-23
 */
@Data
public class CategoryTreeDTO {

    /**
     * 分类ID
     */
    private Integer id;

    /**
     * 分类名称
     */
    private String label;

    /**
     * 父分类ID
     */
    private Integer parentId;

    /**
     * 子分类
     */
    private List<CategoryTreeDTO> children;

    /**
     * 是否锁定（保留字段，用于前端显示）
     */
    private Boolean isLock;

    public CategoryTreeDTO() {
    }

    public CategoryTreeDTO(Integer id, String label, Integer parentId) {
        this.id = id;
        this.label = label;
        this.parentId = parentId;
        this.isLock = false;
    }
}
