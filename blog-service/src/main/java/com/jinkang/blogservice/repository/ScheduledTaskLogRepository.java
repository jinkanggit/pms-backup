package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.ScheduledTaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduledTaskLogRepository extends JpaRepository<ScheduledTaskLog, Integer> {

    List<ScheduledTaskLog> findByTaskIdOrderByExecuteTimeDesc(Integer taskId);
}