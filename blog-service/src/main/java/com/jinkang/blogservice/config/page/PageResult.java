package com.jinkang.blogservice.config.page;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 分页返回类
 * author: Jinking
 * create: 2024-01-08
 */
@Getter
@Setter
public class PageResult<T> {
    /**
     * 当前页码
     */
    private int pageNum;
    /**
     * 每页数量
     */
    private long pageSize;
    /**
     * Offset
     */
    private long offset;
    /**
     * Offset
     */
    private long totalSize;

    /**
     * 存放返回数据
     */
    private List<T> result;

    public PageResult(List<T> list, Pageable page, long total) {
        this.result = list;
        this.pageNum = page.getPageNumber();
        this.pageSize = page.getPageSize();
        this.offset = page.getOffset();
        this.totalSize = total;
    }

}
