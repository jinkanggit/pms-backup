package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.ArticleTagEntity;
import com.jinkang.blogservice.model.ArticleTagModel;

import java.util.List;

/**
 * author: Jinking
 * create: 2023/01/09
 */
public interface ArticleTagService {

    /**
     * 根据文章ID查找
     *
     * @param articleId
     * @return
     */
    List<Integer> findAllByArticleId(Integer articleId);

    /**
     * 新建标签
     *
     * @param articleTagModel
     * @return
     */
    ArticleTagEntity save(ArticleTagModel articleTagModel);

    /**
     * 修改标签
     *
     * @param articleTagModel
     * @return
     */
    ArticleTagEntity updateTag(ArticleTagModel articleTagModel);

    /**
     * 删除标签
     *
     * @param tagId
     * @return
     */
    long deletAtByArticleId(Integer tagId);

    /**
     * 批量添加
     *
     * @param articleTagModels
     * @return
     */
    List<ArticleTagModel> batchAddTag(List<ArticleTagModel> articleTagModels) throws Exception;

}

