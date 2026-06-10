package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Photo;
import com.jinkang.blogservice.repository.PhotoRepository;
import com.jinkang.blogservice.service.PhotoService;
import com.jinkang.blogservice.service.QiniuOssService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
public class PhotoServiceImpl implements PhotoService {

    @Resource
    private PhotoRepository photoRepository;

    @Resource
    private QiniuOssService qiniuOssService;

    @Override
    public PageResult<Photo> getPhotoPage(PageRequest pageRequest, Integer albumId) {
        List<Photo> allPhotos;
        if (albumId != null) {
            allPhotos = photoRepository.findByAlbumIdAndIsDeletedFalse(albumId);
        } else {
            allPhotos = photoRepository.findAll().stream()
                    .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                    .collect(java.util.stream.Collectors.toList());
        }
        allPhotos.sort(Comparator.comparing(Photo::getUpdateTime, Comparator.nullsLast(Comparator.reverseOrder())));

        int page = pageRequest.getPageNumber();
        int size = pageRequest.getPageSize();
        int fromIndex = Math.min(page * size, allPhotos.size());
        int toIndex = Math.min(fromIndex + size, allPhotos.size());

        List<Photo> pagedList = allPhotos.subList(fromIndex, toIndex);
        return new PageResult<>(pagedList, pageRequest, (long) allPhotos.size());
    }

    @Override
    public Photo saveOrUpdate(Photo photo) {
        if (photo.getIsDeleted() == null) {
            photo.setIsDeleted(false);
        }
        return photoRepository.save(photo);
    }

    @Override
    public void deleteById(Integer id) {
        Photo photo = photoRepository.findById(id).orElse(null);
        if (photo != null) {
            // 删除照片原图和缩略图文件
            deleteFileFromStorage(photo.getOriginalPhotoPath());
            deleteFileFromStorage(photo.getThumbnailPath());
            photo.setIsDeleted(true);
            photoRepository.saveAndFlush(photo);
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
    public List<Photo> findByAlbumId(Integer albumId) {
        return photoRepository.findByAlbumIdAndIsDeletedFalse(albumId);
    }

    @Override
    public long countByAlbumId(Integer albumId) {
        return photoRepository.countByAlbumIdAndIsDeletedFalse(albumId);
    }

    @Override
    public Photo findById(Integer id) {
        return photoRepository.findById(id).orElse(null);
    }
}
