package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Category;
import com.jinkang.blogservice.entity.QArticle;
import com.jinkang.blogservice.entity.QCategory;
import com.jinkang.blogservice.model.CategoryModel;
import com.jinkang.blogservice.query.CategoryQuery;
import com.jinkang.blogservice.repository.CategroyRepository;
import com.jinkang.blogservice.service.CategoryService;
import com.jinkang.blogservice.util.PageUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImp implements CategoryService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private CategroyRepository categroyRepository;

    @Override
    public PageResult<Category> getCategoryPage(PageRequest pageRequest) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QCategory qCategory = QCategory.category;

        long total = queryFactory.selectFrom(qCategory).fetchCount();

        List<Category> list = queryFactory.selectFrom(qCategory)
                .offset(PageUtil.getOffset(pageRequest.getPageNumber(), pageRequest.getPageSize()))
                .limit(pageRequest.getPageSize())
                .orderBy(qCategory.updateTime.desc())
                .fetch();

        return new PageResult<>(
                list, pageRequest, total
        );
    }

    @Override
    public Category saveCategory(CategoryModel category) {
        Category category1 = new ObjectMapper().convertValue(category, Category.class);
        return categroyRepository.save(category1);
    }

    @Override
    public Category updateCategory(CategoryModel category) {
        Category category1 = new ObjectMapper().convertValue(category, Category.class);
        return categroyRepository.saveAndFlush(category1);
    }

    @Override
    public void deleteCategory(Integer categoryId) {
        categroyRepository.deleteById(categoryId);
    }

    @Override
    public Optional<Category> findById(Integer categoryId) {
        return categroyRepository.findById(categoryId);
    }

    public Category getCategory(CategoryQuery query) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QCategory qCategory = QCategory.category;

        return queryFactory.selectFrom(qCategory)
                .where(qCategory.categoryName.eq(query.getCategoryName()))
                .orderBy(qCategory.updateTime.desc())
                .fetchOne();
    }

    @Override
    public List<Category> getCategoriesByName(CategoryQuery query) {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QCategory qCategory = QCategory.category;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(query.getCategoryName())) {
            booleanBuilder.and(qCategory.categoryName.likeIgnoreCase(Expressions.asString("%").concat(query.getCategoryName()).concat("%")));
        }

        return queryFactory.selectFrom(qCategory)
                .where(booleanBuilder)
                .orderBy(qCategory.updateTime.desc())
                .fetch();
    }

    @Override
    public List<ProportionOfCategories> getProportionOfCategories() {
        JPAQueryFactory queryFactory = new JPAQueryFactory(entityManager);
        QCategory qCategory = QCategory.category;
        QArticle qArticle = QArticle.article;

        return queryFactory.select(
                        Projections.bean(ProportionOfCategories.class,
                                qArticle.categoryId.count().as("value"), qCategory.categoryName.as("name")
                        )
                ).from(qArticle, qCategory)
                .where(qArticle.categoryId.eq(qCategory.categoryId))
                .groupBy(qArticle.categoryId).fetch();
    }

    @Data
    public static class ProportionOfCategories {
        private String name;
        private Long value;
    }
}
