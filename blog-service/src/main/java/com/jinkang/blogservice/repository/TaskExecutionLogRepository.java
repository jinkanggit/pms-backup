package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.TaskExecutionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
public interface TaskExecutionLogRepository extends JpaRepository<TaskExecutionLog, Long> {

    @Query("SELECT t FROM TaskExecutionLog t " +
            "WHERE (:module IS NULL OR t.module = :module) " +
            "AND (:status IS NULL OR t.status = :status) " +
            "ORDER BY t.executeTime DESC")
    Page<TaskExecutionLog> selectByCondition(@Param("module") String module,
                                             @Param("status") String status,
                                             Pageable pageable);

    @Query("SELECT COUNT(t) FROM TaskExecutionLog t " +
            "WHERE (:module IS NULL OR t.module = :module) " +
            "AND (:status IS NULL OR t.status = :status)")
    long countByCondition(@Param("module") String module, @Param("status") String status);

    @Query(value = "SELECT module, COUNT(*) as total, " +
            "SUM(CASE WHEN status='SUCCESS' THEN 1 ELSE 0 END) as successCount, " +
            "SUM(CASE WHEN status='FAILED' THEN 1 ELSE 0 END) as failCount " +
            "FROM task_execution_log WHERE DATE(execute_time) = CURDATE() GROUP BY module",
            nativeQuery = true)
    List<Map<String, Object>> selectTodayStats();

    @Modifying
    @Query("DELETE FROM TaskExecutionLog t WHERE t.executeTime < :beforeDate")
    int deleteOldLogs(@Param("beforeDate") LocalDateTime beforeDate);
}
