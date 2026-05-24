package com.jinkang.blogservice.query;

import com.jinkang.blogservice.config.page.PageBase;
import com.jinkang.blogservice.enumerate.EventCategoryEnum;
import com.jinkang.blogservice.enumerate.EventPriorityEnum;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
public class PersonalEventQuery extends PageBase {

    private Integer userId;

    private EventCategoryEnum category;

    private EventPriorityEnum priority;

    private EventStatusEnum status;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private String keyword;

    private Boolean allDay;
}
