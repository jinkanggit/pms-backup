package com.jinkang.blogservice.config.page;

import org.springframework.data.domain.PageRequest;

public class PageBase {

    private int page;

    private int size;

    private String sortBy;

    public PageRequest getPageRequest() {
        return PageRequest.of(this.page == 0 ? 1 : this.page, this.size);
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
