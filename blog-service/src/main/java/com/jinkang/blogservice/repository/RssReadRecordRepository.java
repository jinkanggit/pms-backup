package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.RssReadRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface RssReadRecordRepository extends JpaRepository<RssReadRecord, Long> {

    @Query("SELECT r.sourceId as sourceId, r.sourceName as sourceName, COUNT(r) as readCount " +
           "FROM RssReadRecord r WHERE r.readTime BETWEEN :startTime AND :endTime " +
           "GROUP BY r.sourceId, r.sourceName ORDER BY readCount DESC")
    List<Map<String, Object>> getSourceReadStats(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(DISTINCT r.articleId) FROM RssReadRecord r WHERE r.readTime BETWEEN :startTime AND :endTime")
    Long countUniqueArticles(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(DISTINCT r.sourceId) FROM RssReadRecord r WHERE r.readTime BETWEEN :startTime AND :endTime")
    Long countUniqueSources(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(r) FROM RssReadRecord r WHERE r.readTime BETWEEN :startTime AND :endTime")
    Long countTotalRead(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT SUM(r.readDurationSec) FROM RssReadRecord r WHERE r.readTime BETWEEN :startTime AND :endTime")
    Long sumReadDuration(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
