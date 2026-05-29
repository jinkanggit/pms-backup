package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.BookmarkVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookmarkVersionRepository extends JpaRepository<BookmarkVersion, Integer> {

    Optional<BookmarkVersion> findTopByOrderByUploadTimeDesc();

    List<BookmarkVersion> findByStatus(String status);

    long countByStatus(String status);
}
