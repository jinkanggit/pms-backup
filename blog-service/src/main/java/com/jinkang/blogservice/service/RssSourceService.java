package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.model.RssSourceModel;
import com.jinkang.blogservice.query.RssSourceQuery;

/**
 * RSS订阅源服务接口
 */
public interface RssSourceService {

    RssSourceModel createSource(RssSourceQuery query);

    RssSourceModel updateSource(RssSourceQuery query);

    void deleteSource(Integer id);

    RssSourceModel getSourceById(Integer id);

    PageResult<RssSourceModel> getSourcePage(RssSourceQuery query, int pageNum, int pageSize);
}
