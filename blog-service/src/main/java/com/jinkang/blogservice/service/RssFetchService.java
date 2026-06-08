package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.RssFeedMetaModel;
import com.jinkang.blogservice.model.RssFetchResultModel;

/**
 * RSS抓取服务接口
 */
public interface RssFetchService {

    /**
     * 抓取并解析指定订阅源，返回抓取结果
     */
    RssFetchResultModel fetchSource(Integer sourceId);

    /**
     * 获取Feed原始XML内容
     */
    String fetchRawXml(String feedUrl);

    /**
     * 获取Feed元数据
     */
    RssFeedMetaModel fetchFeedMeta(String feedUrl);

    /**
     * 异步提交抓取任务到线程池
     */
    void submitFetchTask(Integer sourceId);
}
