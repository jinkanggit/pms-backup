package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookmarkRepository extends JpaRepository<Bookmark, Integer>, JpaSpecificationExecutor<Bookmark> {

    List<Bookmark> findByVersionId(Integer versionId);

    long countByVersionId(Integer versionId);

    @Query(value = "SELECT * FROM bookmark WHERE ai_analyzed = false", nativeQuery = true)
    List<Bookmark> findNotAnalyzed(Pageable pageable);

    @Query(value = "SELECT * FROM bookmark WHERE last_checked_at < :before OR last_checked_at IS NULL", nativeQuery = true)
    List<Bookmark> findNeedCheck(@Param("before") LocalDateTime before, Pageable pageable);

    @Query(value = "SELECT DISTINCT folder_path FROM bookmark WHERE folder_path IS NOT NULL", nativeQuery = true)
    List<String> findAllFolderPaths();

    long countByIsActive(Boolean isActive);

    @Query(value = "SELECT * FROM bookmark WHERE LOWER(url) = LOWER(:url)", nativeQuery = true)
    List<Bookmark> queryByUrl(@Param("url") String url);

    @Query(value = "SELECT url FROM bookmark", nativeQuery = true)
    List<String> findAllUrls();
}
