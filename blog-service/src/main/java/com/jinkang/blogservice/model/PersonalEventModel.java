package com.jinkang.blogservice.model;

import com.jinkang.blogservice.enumerate.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PersonalEventModel {

    private Integer eventId;

    private String eventTitle;

    private String eventNotes;

    private Integer userId;

    private EventCategoryEnum category;

    private EventPriorityEnum priority;

    private EventStatusEnum status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Boolean allDay;

    private String location;

    private RecurrenceTypeEnum recurrenceType;

    private Integer recurrenceInterval;

    private LocalDateTime recurrenceEndDate;

    private ReminderTypeEnum reminderType;

    private Integer reminderMinutesBefore;

    private String reminderEmail;

    private Boolean reminderSent;

    private LocalDateTime lastReminderTime;

    private LocalDateTime completeTime;

    private String createBy;

    private String eventColor;

    private Boolean isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private List<SubTaskItem> subTasks;

    @Data
    public static class SubTaskItem {
        private Integer subTaskId;
        private String title;
        private Boolean completed;
        private Integer sortOrder;
    }
}
