package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.ScheduledTaskConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScheduledTaskConfigRepository extends JpaRepository<ScheduledTaskConfig, Integer> {

    Optional<ScheduledTaskConfig> findTopByOrderByIdAsc();
}