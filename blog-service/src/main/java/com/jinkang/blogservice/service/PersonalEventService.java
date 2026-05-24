package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.model.PersonalEventModel;
import com.jinkang.blogservice.query.PersonalEventQuery;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface PersonalEventService {

    PersonalEvent getEventById(Integer eventId);

    PageResult<PersonalEvent> getEventPage(PersonalEventQuery query, PageRequest pageRequest);

    PersonalEvent saveEvent(PersonalEventModel event);

    PersonalEvent updateEvent(PersonalEventModel event);

    void deleteEvent(Integer eventId);

    void completeEvent(Integer eventId);

    List<PersonalEvent> getEventsByUserId(Integer userId);

    List<PersonalEvent> getEventsByDateRange(Integer userId, LocalDateTime start, LocalDateTime end);

    List<PersonalEvent> getEventsByStatus(Integer userId, com.jinkang.blogservice.enumerate.EventStatusEnum status);

    List<PersonalEvent> getEventsByPriority(Integer userId, com.jinkang.blogservice.enumerate.EventPriorityEnum priority);

    List<PersonalEvent> getEventsByCategory(Integer userId, com.jinkang.blogservice.enumerate.EventCategoryEnum category);

    List<PersonalEvent> getTodayEvents(Integer userId);

    List<PersonalEvent> getUpcomingEvents(Integer userId, int days);

    List<PersonalEvent> getOverdueEvents(Integer userId);

    List<PersonalEvent> getEventsNeedingReminder(LocalDateTime beforeTime);

    void markReminderSent(Integer eventId, LocalDateTime sentTime);

    long countByStatus(Integer userId, com.jinkang.blogservice.enumerate.EventStatusEnum status);

    long countByPriority(Integer userId, com.jinkang.blogservice.enumerate.EventPriorityEnum priority);

    long countByCategory(Integer userId, com.jinkang.blogservice.enumerate.EventCategoryEnum category);
}
