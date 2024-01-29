package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.entity.User;
import com.github.pagehelper.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CategroyRepository extends JpaRepository<Category, Integer>, QuerydslPredicateExecutor<Category> {

//    Page<Category> findAll(PageResult pageResult);
}
