package com.jinkang.blogservice.query;

import lombok.Data;

import java.util.List;

/**
 * 书签查询条件模型
 * 用于书签的查询、创建和更新操作
 * author: Jinking
 */
@Data
public class BookmarkQuery {

    /**
     * 书签ID
     */
    private Integer id;

    /**
     * 搜索关键词（用于模糊搜索标题或URL）
     */
    private String keyword;

    /**
     * 标签名称（单个标签过滤）
     */
    private String tag;

    /**
     * 文件夹路径
     */
    private String folderPath;

    /**
     * 是否活跃（链接是否有效）
     */
    private Boolean isActive;

    /**
     * 是否已进行AI分析
     */
    private Boolean aiAnalyzed;

    /**
     * 导入版本ID
     */
    private Integer versionId;

    /**
     * 书签URL地址
     */
    private String url;

    /**
     * 书签标题
     */
    private String title;

    /**
     * AI生成的描述摘要
     */
    private String aiDescription;

    /**
     * 标签列表（多个标签过滤）
     */
    private List<String> tags;
}
