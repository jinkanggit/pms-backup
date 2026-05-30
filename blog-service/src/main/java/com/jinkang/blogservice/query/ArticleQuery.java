package com.jinkang.blogservice.query;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.enumerate.ArticleArtStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * author: jinKing
 * create: 2021-12-31
 */
@Getter
@Setter
public class ArticleQuery extends PageBase {

    private Integer articleId;
    /**
     * 作者
     */
    private String author;

    /**
     * 文章标题
     */
    private String title;

    /**
     * 用户id
     */
    private Integer userId;

    /**
     * 分类ID
     */
    private Integer categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 文章内容
     */
    private String content;

    /**
     * 文章浏览量
     */
    private Long views;

    /**
     * 文章总字数
     */
    private Long totalWords;

    /**
     * 评论id
     */
    private Integer commentableId;

    /**
     * 发布，默认0, 0-发布, 1-草稿
     */
    private ArticleArtStatusEnum artStatus;

    /**
     * 描述
     */
    private String description;

    /**
     * 文章logo
     */
    private String imageUrl;


    /**
     * 文章标签集合
     */
    private List<String> tagNameList;

    /**
     * 是否发送至有道云笔记
     */
    private Boolean sendToYoudao;

    /**
     * 有道云笔记接收邮箱
     */
    private String youdaoEmail;

}

