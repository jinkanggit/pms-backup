package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.RssReadStat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RssReadStatRepository extends JpaRepository<RssReadStat, Long> {

    Optional<RssReadStat> findByStatDate(LocalDate statDate);

    @Query("SELECT s FROM RssReadStat s WHERE s.statDate BETWEEN :startDate AND :endDate ORDER BY s.statDate ASC")
    List<RssReadStat> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(s.totalRead) FROM RssReadStat s WHERE s.statDate >= :startDate")
    Long getTotalReadSince(@Param("startDate") LocalDate startDate);

    @Query("SELECT SUM(s.totalReadTimeSec) FROM RssReadStat s WHERE s.statDate >= :startDate")
    Long getTotalReadTimeSince(@Param("startDate") LocalDate startDate);
}
