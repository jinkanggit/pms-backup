package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Photo;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface PhotoService {

    PageResult<Photo> getPhotoPage(PageRequest pageRequest, Integer albumId);

    Photo saveOrUpdate(Photo photo);

    void deleteById(Integer id);

    List<Photo> findByAlbumId(Integer albumId);

    long countByAlbumId(Integer albumId);

    Photo findById(Integer id);
}
