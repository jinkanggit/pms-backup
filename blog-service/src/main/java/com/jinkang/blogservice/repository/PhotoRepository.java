package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Integer> {

    List<Photo> findByAlbumIdAndIsDeletedFalse(Integer albumId);

    long countByAlbumIdAndIsDeletedFalse(Integer albumId);
}
