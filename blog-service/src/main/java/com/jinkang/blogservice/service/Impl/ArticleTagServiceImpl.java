package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.ArticleTagEntity;
import com.jinkang.blogservice.entity.QArticleTagEntity;
import com.jinkang.blogservice.model.ArticleTagModel;
import com.jinkang.blogservice.repository.ArticleTagRepository;
import com.jinkang.blogservice.service.ArticleTagService;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Service
public class ArticleTagServiceImpl implements ArticleTagService {

    @PersistenceContext
    private EntityManager entityManager;

    @Resource
    private ArticleTagRepository articleTagRepository;

    JPAQueryFactory jpaQueryFactory;

    public ArticleTagServiceImpl(EntityManager entityManager) {
        this.jpaQueryFactory = new JPAQueryFactory(entityManager);
    }

    @Override
    public List<Integer> findAllByArticleId(Integer articleId) {
        QArticleTagEntity qArticleTagEntity = QArticleTagEntity.articleTagEntity;
        return jpaQueryFactory.select(qArticleTagEntity.tagId).from(qArticleTagEntity)
                .where(qArticleTagEntity.articleId.eq(articleId))
                .orderBy(qArticleTagEntity.updateTime.desc())
                .fetch();
    }

    @Override
    public ArticleTagEntity save(ArticleTagModel articleTagModel) {
        ArticleTagEntity articleTagEntity = new ArticleTagEntity();
        BeanUtils.copyProperties(articleTagModel, articleTagEntity);
        return articleTagRepository.save(articleTagEntity);
    }

    @Override
    public ArticleTagEntity updateTag(ArticleTagModel articleTagModel) {
        ArticleTagEntity articleTagEntity = new ArticleTagEntity();
        BeanUtils.copyProperties(articleTagModel, articleTagEntity);
        return articleTagRepository.saveAndFlush(articleTagEntity);
    }

    @Override
    public long deletAtByArticleId(Integer id) {
        QArticleTagEntity qArticleTagEntity = QArticleTagEntity.articleTagEntity;

        return jpaQueryFactory.delete(qArticleTagEntity)
                .where(qArticleTagEntity.articleId.eq(id))
                .execute();
    }

    @Override
    @Transactional
    public List<ArticleTagModel> batchAddTag(List<ArticleTagModel> articleTagModels) throws Exception {
        for (ArticleTagModel articleTagModel : articleTagModels) {
            if (findAllByArticleId(articleTagModel.getArticleId()).size() >= 10) {
                throw new Exception("该文章添加标签已超过十个，添加失败！");
            }
            ArticleTagEntity articleTagEntity = new ArticleTagEntity();
            BeanUtils.copyProperties(articleTagModel, articleTagEntity);
            articleTagRepository.save(articleTagEntity);
        }
        return articleTagModels;
    }

}
