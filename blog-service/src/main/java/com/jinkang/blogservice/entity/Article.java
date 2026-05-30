package com.jinkang.blogservice.entity;

import com.jinkang.blogservice.enumerate.ArticleArtStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;

/**
 * @author: KingKang
 * @create: 2024-01-10
 */
@Data
@Entity(name = "person_article")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Article extends IDEntity {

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
     * 分类id
     */
    @Column(name = "category_id")
    private Integer categoryId;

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
    @Column(name = "total_words")
    private Long totalWords;

    /**
     * 评论id
     */
    @Column(name = "commentable_id")
    private Integer commentableId;

    /**
     * 发布，默认0, 0-发布, 1-草稿
     */
    @Column(name = "art_status")
    @Enumerated(EnumType.STRING)
    private ArticleArtStatusEnum artStatus;

    /**
     * 描述
     */
    private String description;

    /**
     * 文章logo
     */
    @Column(name = "image_url")
    private String imageUrl;

    /**
     * 是否发送至有道云笔记
     */
    @Column(name = "send_to_youdao")
    private Boolean sendToYoudao;

    /**
     * 有道云笔记接收邮箱
     */
    @Column(name = "youdao_email")
    private String youdaoEmail;

    /**
     * 邮件发送状态：0-未发送, 1-已发送, 2-发送成功
     */
    @Column(name = "email_send_status")
    private Integer emailSendStatus;
}