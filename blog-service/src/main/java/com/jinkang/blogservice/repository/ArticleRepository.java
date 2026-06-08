package com.jinkang.blogservice.repository;

import com.jinkang.blogservice.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Integer>, JpaSpecificationExecutor<Article> {

    @Query(value = "SELECT count(person_article.id) as 'value',DATE_FORMAT(person_article.update_time,'%Y%m%d') as 'name'\n" +
            "FROM person_article\n" +
            "where DATE_SUB(CURDATE(), INTERVAL 7 DAY) <= date(person_article.update_time)\n" +
            "group by DATE_FORMAT(person_article.update_time,'%Y%m%d')", nativeQuery = true)
    List<Map<String, Integer>> getArticleInLastWeek();
}
