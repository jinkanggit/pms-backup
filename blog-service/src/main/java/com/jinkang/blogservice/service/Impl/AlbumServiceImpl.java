package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Album;
import com.jinkang.blogservice.entity.Photo;
import com.jinkang.blogservice.repository.AlbumRepository;
import com.jinkang.blogservice.repository.PhotoRepository;
import com.jinkang.blogservice.service.AlbumService;
import com.jinkang.blogservice.service.QiniuOssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AlbumServiceImpl implements AlbumService {

    @Resource
    private AlbumRepository albumRepository;

    @Resource
    private PhotoRepository photoRepository;

    @Resource
    private QiniuOssService qiniuOssService;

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
            // 删除相册封面图
            deleteFileFromStorage(album.getAlbumPhotoPath());

            // 同时软删除该相册下的所有照片，并删除照片文件
            List<Photo> photos = photoRepository.findByAlbumIdAndIsDeletedFalse(id);
            for (Photo photo : photos) {
                photo.setIsDeleted(true);
                deleteFileFromStorage(photo.getOriginalPhotoPath());
                deleteFileFromStorage(photo.getThumbnailPath());
            }
            photoRepository.saveAll(photos);

            album.setIsDeleted(true);
            albumRepository.saveAndFlush(album);
        }
    }

    private void deleteFileFromStorage(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return;
        }
        if (filePath.startsWith("http://") || filePath.startsWith("https://")) {
            // OSS文件
            try {
                qiniuOssService.delete(filePath);
                log.info("已删除OSS文件: {}", filePath);
            } catch (Exception e) {
                log.warn("删除OSS文件失败: {}, 原因: {}", filePath, e.getMessage());
            }
        } else {
            // 本地文件
            File file = new File(filePath);
            if (file.exists()) {
                if (file.delete()) {
                    log.info("已删除本地文件: {}", filePath);
                } else {
                    log.warn("删除本地文件失败: {}", filePath);
                }
            }
        }
    }

    @Override
    public Album findById(Integer id) {
        return albumRepository.findById(id).orElse(null);
    }
}
