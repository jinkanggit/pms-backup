package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.AuditingEntity;
import com.jinkang.blogservice.entity.Tag;
import com.jinkang.blogservice.enumerate.ArticleArtStatusEnum;
import com.querydsl.core.annotations.QueryProjection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArticleModel extends AuditingEntity {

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
     * 分类id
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
     * 文章标签
     */
    private List<Tag> tagList;

    /**
     * 文章标签名称集合
     */
    private List<String> tagNameList;

    /**
     * 邮件发送状态：0-未发送, 1-已发送, 2-发送成功
     */
    private Integer emailSendStatus;


    @QueryProjection
    public ArticleModel(Integer articleId, String author, String title, String categoryName,
                        String content, Long views, Long totalWords, Integer commentableId,
                        ArticleArtStatusEnum artStatus, String description, String imageUrl,
                        List<Tag> tagList, LocalDateTime createTime, LocalDateTime updateTime) {
        this.articleId = articleId;
        this.author = author;
        this.title = title;
        this.categoryName = categoryName;
        this.content = content;
        this.views = views;
        this.totalWords = totalWords;
        this.commentableId = commentableId;
        this.artStatus = artStatus;
        this.description = description;
        this.imageUrl = imageUrl;
        this.tagList = tagList;
        super.setCreateTime(createTime);
        super.setUpdateTime(updateTime);
    }


}
