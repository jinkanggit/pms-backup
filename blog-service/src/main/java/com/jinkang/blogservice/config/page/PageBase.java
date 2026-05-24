package com.jinkang.blogservice.config.page;

import org.springframework.data.domain.PageRequest;

public class PageBase {

    private int page;

    private int size;

    private String sortBy;

    public PageRequest getPageRequest() {
        // 前端传入的page是1-indexed，需要转换为0-indexed
        int pageNumber = this.page <= 0 ? 0 : this.page - 1;
        return PageRequest.of(pageNumber, this.size);
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }
}
