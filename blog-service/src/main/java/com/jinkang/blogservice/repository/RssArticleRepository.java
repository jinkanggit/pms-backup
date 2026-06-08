package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.RssArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RssArticleRepository extends JpaRepository<RssArticle, Integer>, JpaSpecificationExecutor<RssArticle> {

    Optional<RssArticle> findByGuid(String guid);

    List<RssArticle> findBySourceId(Integer sourceId);

    long countBySourceIdAndIsRead(Integer sourceId, Boolean isRead);

    long countBySourceId(Integer sourceId);

    long countByIsRead(Boolean isRead);

    long countByIsStarred(Boolean isStarred);

    @Modifying
    @Transactional
    @Query("DELETE FROM rss_article WHERE sourceId = :sourceId")
    void deleteBySourceId(@Param("sourceId") Integer sourceId);

    @Modifying
    @Transactional
    @Query("UPDATE rss_article SET isRead = true WHERE sourceId = :sourceId AND isRead = false")
    void batchMarkAsReadBySourceId(@Param("sourceId") Integer sourceId);

    @Modifying
    @Transactional
    @Query("DELETE FROM rss_article WHERE publishedAt < :beforeDate AND isStarred = false")
    int deleteOldArticles(@Param("beforeDate") LocalDateTime beforeDate);

    @Modifying
    @Transactional
    @Query("SELECT COUNT(a) FROM rss_article a WHERE a.publishedAt < :beforeDate AND a.isStarred = false")
    long countOldArticles(@Param("beforeDate") LocalDateTime beforeDate);
}
