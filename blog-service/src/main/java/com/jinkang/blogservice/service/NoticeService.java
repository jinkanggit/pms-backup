package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.Notice;
import com.jinkang.blogservice.model.NoticeModel;
import org.springframework.data.domain.PageRequest;

import java.util.List;

/**
 * @author: KingKang
 * @create: 2021-11-23
 */
public interface NoticeService {

    /**
     * 根据ID获取公告信息
     *
     * @return
     */
    Notice getNoticeById(Integer noticeId);

    /**
     * 获取所有的分类（分页）
     *
     * @return
     */
    PageResult<Notice> getNoticePage(PageRequest pageRequest);

    /**
     * 新建分类
     *
     * @param notice
     * @return
     */
    Notice saveNotice(NoticeModel notice);

    /**
     * 修改分类
     *
     * @param notice
     * @return
     */
    Notice updateNotice(NoticeModel notice);

    /**
     * 删除分类
     *
     * @param noticeId
     */
    void deleteNotice(Integer noticeId);

    /**
     * 获取最近五条通知
     */
    List<Notice> getLastFiveNotice();

}

