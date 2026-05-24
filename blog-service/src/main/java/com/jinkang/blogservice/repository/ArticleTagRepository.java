package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.ArticleTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleTagRepository extends JpaRepository<ArticleTagEntity, Integer> {
}
