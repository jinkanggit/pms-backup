package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.LoginOperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface LoginOperationLogRepository extends JpaRepository<LoginOperationLog, Integer>, QuerydslPredicateExecutor<LoginOperationLog> {
}
