package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Integer>, QuerydslPredicateExecutor<Tag>, PagingAndSortingRepository<Tag, Integer> {

}
