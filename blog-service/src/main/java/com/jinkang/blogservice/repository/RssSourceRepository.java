package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.RssSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RssSourceRepository extends JpaRepository<RssSource, Integer>, JpaSpecificationExecutor<RssSource> {

    Optional<RssSource> findByFeedUrl(String feedUrl);

    List<RssSource> findByFolderId(Integer folderId);

    List<RssSource> findByEnabled(Boolean enabled);

    @Query("SELECT s FROM rss_source s WHERE s.enabled = true AND (s.lastFetchTime IS NULL OR s.lastFetchTime < :threshold)")
    List<RssSource> findDueSources(@Param("threshold") LocalDateTime threshold);
}
