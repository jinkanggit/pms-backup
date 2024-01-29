package com.jinkang.blogservice.model;

import com.jinkang.blogservice.entity.AuditingEntity;
import com.jinkang.blogservice.enumerate.NoticeTypeEnum;
import lombok.Data;

/**
 * 通知公告
 */

@Data
public class NoticeModel extends AuditingEntity {

    /**
     * 主键
     */
    private int noticeId;

    /**
     * 公告标题
     */
    private String noticeTitle;

    /**
     * 公告类型，默认0, 0-公告, 1-通知, 2-提醒
     */
    private NoticeTypeEnum noticeType;

    /**
     * 状态，默认0, 0-正常, 1-关闭
     */
    private int status;

    /**
     * 公告内容
     */
    private String noticeContent;

    /**
     * 创建者
     */
    private String createBy;

}
