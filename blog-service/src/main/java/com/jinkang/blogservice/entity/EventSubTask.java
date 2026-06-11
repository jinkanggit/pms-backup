package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

/**
 * 事件子任务实体类
 * 用于存储个人事件的子任务信息
 * author: Jinking
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "event_sub_task")
public class EventSubTask extends AuditingEntity {

    /**
     * 子任务ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sub_task_id")
    private Integer subTaskId;

    /**
     * 关联事件ID
     */
    @Column(name = "event_id", nullable = false)
    private Integer eventId;

    /**
     * 子任务标题
     */
    @Column(name = "title", nullable = false)
    private String title;

    /**
     * 是否已完成
     */
    @Column(name = "completed")
    private Boolean completed = false;

    /**
     * 排序顺序
     */
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
