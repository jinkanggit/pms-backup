package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

/**
 * 定时任务配置实体
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "scheduled_task_config")
public class ScheduledTaskConfig extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "task_name")
    private String taskName;

    @Column(name = "enabled")
    private Boolean enabled;

    @Column(name = "include_weather")
    private Boolean includeWeather;

    @Column(name = "include_events")
    private Boolean includeEvents;

    @Column(name = "event_status_filter", columnDefinition = "TEXT")
    private String eventStatusFilter;

    @Column(name = "cron_expression")
    private String cronExpression;

    @Column(name = "interval_type")
    private String intervalType;

    @Column(name = "interval_value")
    private Integer intervalValue;

    @Column(name = "recipient_email")
    private String recipientEmail;

    @Column(name = "email_subject")
    private String emailSubject;
}