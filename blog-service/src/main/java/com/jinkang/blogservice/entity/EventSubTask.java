package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "event_sub_task")
public class EventSubTask extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sub_task_id")
    private Integer subTaskId;

    @Column(name = "event_id", nullable = false)
    private Integer eventId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "completed")
    private Boolean completed = false;

    @Column(name = "sort_order")
    private Integer sortOrder = 0;
}
