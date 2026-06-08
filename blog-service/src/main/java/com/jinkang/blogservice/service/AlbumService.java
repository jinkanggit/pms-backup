package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Album;
import org.springframework.data.domain.PageRequest;

public interface AlbumService {

    PageResult<Album> getAlbumPage(PageRequest pageRequest);

    Album saveOrUpdate(Album album);

    void deleteById(Integer id);

    Album findById(Integer id);
}
