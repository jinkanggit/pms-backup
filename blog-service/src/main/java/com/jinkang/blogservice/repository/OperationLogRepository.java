package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Integer>, QuerydslPredicateExecutor<OperationLog> {
}
