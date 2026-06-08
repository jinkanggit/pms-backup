package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.jinkang.blogservice.enumerate.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "person_event")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class PersonalEvent extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Integer eventId;

    @Column(name = "event_title")
    private String eventTitle;

    @Column(name = "event_notes")
    private String eventNotes;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "category")
    @Enumerated(EnumType.STRING)
    private EventCategoryEnum category;

    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private EventPriorityEnum priority;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private EventStatusEnum status;

    @Column(name = "start_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Column(name = "all_day")
    private Boolean allDay;

    @Column(name = "location")
    private String location;

    @Column(name = "recurrence_type")
    @Enumerated(EnumType.STRING)
    private RecurrenceTypeEnum recurrenceType;

    @Column(name = "recurrence_interval")
    private Integer recurrenceInterval;

    @Column(name = "recurrence_end_date")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recurrenceEndDate;

    @Column(name = "reminder_type")
    @Enumerated(EnumType.STRING)
    private ReminderTypeEnum reminderType;

    @Column(name = "reminder_minutes_before")
    private Integer reminderMinutesBefore;

    @Column(name = "is_reminder_sent")
    private Boolean reminderSent;

    @Column(name = "last_reminder_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastReminderTime;

    @Column(name = "complete_time")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @Column(name = "create_by")
    private String createBy;

    @Column(name = "event_color")
    private String eventColor;

    // 邮件提醒地址，可填写多个，用逗号分隔
    @Column(name = "reminder_email")
    private String reminderEmail;

    @Column(name = "is_deleted")
    private Boolean isDeleted;
}
