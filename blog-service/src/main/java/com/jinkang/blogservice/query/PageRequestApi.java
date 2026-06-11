package com.jinkang.blogservice.query;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.validation.Valid;

/**
 * 分页请求API封装类
 * 用于封装分页查询请求，包含查询条件体和分页参数
 *
 * @param <T> 查询条件体类型
 * @author Jinking
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PageRequestApi<T> {

    /**
     * 查询条件体
     */
    @Valid
    private T body = null;

    /**
     * 页码（从1开始）
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 10;

    public PageRequestApi() {
    }

    public PageRequestApi(T body) {
        this.body = body;
    }

    /**
     * 创建PageRequestApi实例
     *
     * @param body 查询条件体
     * @param <T>  查询条件类型
     * @return PageRequestApi实例
     */
    public static <T> PageRequestApi<T> instance(T body) {
        return new PageRequestApi(body);
    }

    public T getBody() {
        return this.body;
    }

    public void setBody(final T body) {
        this.body = body;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
