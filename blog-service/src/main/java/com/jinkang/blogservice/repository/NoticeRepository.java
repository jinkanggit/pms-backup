package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.entity.Notice;
import com.jinkang.blogservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Integer>, QuerydslPredicateExecutor<Notice> {

}
