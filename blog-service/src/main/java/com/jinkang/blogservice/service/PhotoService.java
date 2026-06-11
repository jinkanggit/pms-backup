package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Photo;
import org.springframework.data.domain.PageRequest;

import java.util.List;

/**
 * 照片服务接口
 * 提供照片的CRUD操作
 * author: Jinking
 */
public interface PhotoService {

    /**
     * 分页查询照片列表
     *
     * @param pageRequest 分页请求
     * @param albumId     相册ID（可选，用于筛选特定相册的照片）
     * @return 分页结果
     */
    PageResult<Photo> getPhotoPage(PageRequest pageRequest, Integer albumId);

    /**
     * 保存或更新照片
     *
     * @param photo 照片实体
     * @return 保存后的照片实体
     */
    Photo saveOrUpdate(Photo photo);

    /**
     * 根据ID删除照片
     *
     * @param id 照片ID
     */
    void deleteById(Integer id);

    /**
     * 根据相册ID获取照片列表
     *
     * @param albumId 相册ID
     * @return 照片列表
     */
    List<Photo> findByAlbumId(Integer albumId);

    /**
     * 根据相册ID统计照片数量
     *
     * @param albumId 相册ID
     * @return 照片数量
     */
    long countByAlbumId(Integer albumId);

    /**
     * 根据ID获取照片详情
     *
     * @param id 照片ID
     * @return 照片实体
     */
    Photo findById(Integer id);
}
