package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.EventSubTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventSubTaskRepository extends JpaRepository<EventSubTask, Integer> {

    List<EventSubTask> findByEventIdOrderBySortOrderAsc(Integer eventId);

    void deleteByEventId(Integer eventId);
}
