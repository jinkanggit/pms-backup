package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Album;
import com.jinkang.blogservice.entity.Photo;
import com.jinkang.blogservice.repository.AlbumRepository;
import com.jinkang.blogservice.repository.PhotoRepository;
import com.jinkang.blogservice.service.AlbumService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlbumServiceImpl implements AlbumService {

    @Resource
    private AlbumRepository albumRepository;

    @Resource
    private PhotoRepository photoRepository;

    @Override
    public PageResult<Album> getAlbumPage(PageRequest pageRequest) {
        List<Album> allAlbums = albumRepository.findByIsDeletedFalse();
        allAlbums.sort(Comparator.comparing(Album::getUpdateTime, Comparator.nullsLast(Comparator.reverseOrder())));

        int page = pageRequest.getPageNumber();
        int size = pageRequest.getPageSize();
        int fromIndex = Math.min(page * size, allAlbums.size());
        int toIndex = Math.min(fromIndex + size, allAlbums.size());

        List<Album> pagedList = allAlbums.subList(fromIndex, toIndex);
        // 填充每个相册的照片数量
        for (Album album : pagedList) {
            album.setPhotoCount(photoRepository.countByAlbumIdAndIsDeletedFalse(album.getId()));
        }
        return new PageResult<>(pagedList, pageRequest, (long) allAlbums.size());
    }

    @Override
    public Album saveOrUpdate(Album album) {
        if (album.getIsDeleted() == null) {
            album.setIsDeleted(false);
        }
        return albumRepository.save(album);
    }

    @Override
    public void deleteById(Integer id) {
        Album album = albumRepository.findById(id).orElse(null);
        if (album != null) {
            album.setIsDeleted(true);
            albumRepository.saveAndFlush(album);

            // 同时软删除该相册下的所有照片
            List<Photo> photos = photoRepository.findByAlbumIdAndIsDeletedFalse(id);
            for (Photo photo : photos) {
                photo.setIsDeleted(true);
            }
            photoRepository.saveAll(photos);
        }
    }

    @Override
    public Album findById(Integer id) {
        return albumRepository.findById(id).orElse(null);
    }
}
