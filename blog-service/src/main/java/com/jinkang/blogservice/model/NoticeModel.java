package com.jinkang.blogservice.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告实体类
 *
 * @author: KingKang
 **/
@Data
public class NoticeModel {

    /**
     * 公告id
     */
    private Integer noticeId;

    /**
     * 公告标题
     */
    private String noticeTitle;

    /**
     * 公告类型: 0-公告, 1-通知, 2-提醒
     */
    private Integer noticeType;

    /**
     * 公告状态
     */
    private Integer status;

    /**
     * 公告内容
     */
    private String noticeContent;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
