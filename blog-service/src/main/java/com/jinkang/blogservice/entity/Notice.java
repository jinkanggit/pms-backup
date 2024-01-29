package com.jinkang.blogservice.entity;

import com.jinkang.blogservice.enumerate.NoticeTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

/**
 * 通知公告
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_notice")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class Notice extends AuditingEntity {

    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notice_id")
    private int noticeId;

    /**
     * 公告标题
     */
    @Column(name = "notice_title")
    private String noticeTitle;

    /**
     * 公告类型，默认0, 0-公告, 1-通知, 2-提醒
     */
    @Column(name = "notice_type")
    private NoticeTypeEnum noticeType;

    /**
     * 状态，默认0, 0-正常, 1-关闭
     */
    @Column(name = "notice_status")
    private int status;

    /**
     * 公告内容
     */
    @Column(name = "notice_content")
    private String noticeContent;

    /**
     * 创建者
     */
    @Column(name = "create_by")
    private String createBy;

}
