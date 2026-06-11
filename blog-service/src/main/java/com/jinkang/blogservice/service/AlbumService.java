package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Album;
import org.springframework.data.domain.PageRequest;

/**
 * 相册服务接口
 * 提供相册的CRUD操作
 * author: Jinking
 */
public interface AlbumService {

    /**
     * 分页查询相册列表
     *
     * @param pageRequest 分页请求
     * @return 分页结果
     */
    PageResult<Album> getAlbumPage(PageRequest pageRequest);

    /**
     * 保存或更新相册
     *
     * @param album 相册实体
     * @return 保存后的相册实体
     */
    Album saveOrUpdate(Album album);

    /**
     * 根据ID删除相册
     *
     * @param id 相册ID
     */
    void deleteById(Integer id);

    /**
     * 根据ID获取相册详情
     *
     * @param id 相册ID
     * @return 相册实体
     */
    Album findById(Integer id);
}
