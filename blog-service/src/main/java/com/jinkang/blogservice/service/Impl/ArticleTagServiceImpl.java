package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.ArticleTagEntity;
import com.jinkang.blogservice.model.ArticleTagModel;
import com.jinkang.blogservice.repository.ArticleTagRepository;
import com.jinkang.blogservice.service.ArticleTagService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArticleTagServiceImpl implements ArticleTagService {

    @Resource
    private ArticleTagRepository articleTagRepository;

    @Override
    public List<Integer> findAllByArticleId(Integer articleId) {
        List<ArticleTagEntity> tags = articleTagRepository.findAll();
        return tags.stream()
                .filter(t -> articleId.equals(t.getArticleId()))
                .map(ArticleTagEntity::getTagId)
                .collect(Collectors.toList());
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
        List<ArticleTagEntity> tags = articleTagRepository.findAll();
        List<ArticleTagEntity> toDelete = tags.stream()
                .filter(t -> id.equals(t.getArticleId()))
                .collect(Collectors.toList());
        long count = toDelete.size();
        articleTagRepository.deleteAll(toDelete);
        return count;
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