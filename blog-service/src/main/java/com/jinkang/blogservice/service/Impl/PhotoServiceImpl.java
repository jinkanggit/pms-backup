package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Photo;
import com.jinkang.blogservice.repository.PhotoRepository;
import com.jinkang.blogservice.service.PhotoService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;

@Service
public class PhotoServiceImpl implements PhotoService {

    @Resource
    private PhotoRepository photoRepository;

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
            photo.setIsDeleted(true);
            photoRepository.saveAndFlush(photo);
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
