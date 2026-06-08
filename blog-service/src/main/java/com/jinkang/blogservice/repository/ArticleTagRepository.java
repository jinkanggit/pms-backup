package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.ArticleTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleTagRepository extends JpaRepository<ArticleTagEntity, Integer> {

    List<ArticleTagEntity> findByArticleId(Integer articleId);

    List<ArticleTagEntity> findByArticleIdIn(List<Integer> articleIds);
}
