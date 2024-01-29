package com.jinkang.blogservice.util;

public class PageUtil {

    /**
     * 分页信息封装
     * param pageRequest
     * param pageInfo
     * return
     */
//    public static PageResult getPageResult(PageRequest pageRequest, PageInfo<?> pageInfo) {
//        PageResult pageResult = new PageResult();
//        pageResult.setPageNum(pageRequest.getPageNumber());
//        pageResult.setPageSize(pageRequest.getPageSize());
//        pageResult.setTotalSize(pageInfo.getTotal());
//        pageResult.setTotalPages(pageInfo.getPages());
//        pageResult.setResult(pageInfo.getList());
//        return pageResult;
//    }
    public static Long getOffset(Integer pageNum, Integer pageSize) {
        return (long) (pageNum - 1) * pageSize;
    }
}
