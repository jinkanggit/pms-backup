package com.jinkang.blogservice.query;

import lombok.Data;

@Data
public class CategoryQuery {

    // 分类名称
    private String categoryName;

    // 父分类ID
    private Integer parentCategoryId;
}
