package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.RssArticleModel;
import com.jinkang.blogservice.query.RssArticleQuery;

import java.util.List;

/**
 * RSS文章服务接口
 */
public interface RssArticleService {

    PageResult<RssArticleModel> getArticlePage(RssArticleQuery query, int pageNum, int pageSize);

    RssArticleModel getArticleById(Integer id);

    void markAsRead(Integer id);

    void markAsUnread(Integer id);

    void toggleStar(Integer id);

    void batchMarkAsRead(List<Integer> ids);

    long getUnreadCount();

    long getStarredCount();
}
