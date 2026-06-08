package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.ArticleModel;
import com.jinkang.blogservice.query.ArticleQuery;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * author: Jinking
 * create: 2024-01-10
 */
public interface ArticleService {

    /**
     * 获取所有的文章（分页）
     *
     * @return
     */
    PageResult<ArticleModel> getArticlePage(ArticleQuery articleQuery);

    /**
     * 新建文章
     *
     * @param articleBO
     * @return
     */
    void saveOrUpdateArticle(ArticleQuery articleBO);

    /**
     * 修改文章
     *
     * @param articleBO
     * @return
     */
    void updateArticle(ArticleQuery articleBO);

    /**
     * 删除文章
     *
     * @param articleId
     */
    void deleteArticle(Integer articleId);

    /**
     * 根据文章id查找文章
     *
     * @param articleId
     * @return
     */
    ArticleModel findById(Integer articleId);

    /**
     * 文件上传
     */
    String uploadFile(MultipartFile file);

    /**
     * 按文章ID上传文件
     */
    String uploadFileWithArticleId(MultipartFile file, Integer articleId);

    /**
     * 上传文件到指定目录
     */
    String uploadFileToCategory(MultipartFile file, String category);

    /**
     * 音频文件上传
     */
    String uploadAudioFile(MultipartFile file);

    /**
     * 删除文件
     */
    void deleteFile(String filePath);


    /**
     * 最近7天发文数量
     *
     * @return
     */
    List<Map<String, Integer>> getArticleInLastWeek();

    /**
     * AI生成文章内容
     *
     * @param title 标题
     * @param description 摘要
     * @return 生成的HTML内容
     */
    String generateArticleContentByAi(String title, String description);

    com.jinkang.blogservice.controller.ArticleController.AiGenerateResult generateArticleByAi(String title);

}