package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.enumerate.EventCategoryEnum;
import com.jinkang.blogservice.enumerate.EventPriorityEnum;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.model.PersonalEventModel;
import com.jinkang.blogservice.query.PersonalEventQuery;
import com.jinkang.blogservice.repository.PersonalEventRepository;
import com.jinkang.blogservice.service.PersonalEventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PersonalEventServiceImpl implements PersonalEventService {

    private static final Logger log = LoggerFactory.getLogger(PersonalEventServiceImpl.class);

    @Resource
    private PersonalEventRepository personalEventRepository;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public PersonalEvent getEventById(Integer eventId) {
        return personalEventRepository.findById(eventId).orElse(null);
    }

    @Override
    public PageResult<PersonalEvent> getEventPage(PersonalEventQuery query, PageRequest pageRequest) {
        List<PersonalEvent> allEvents = personalEventRepository.findAll();

        List<PersonalEvent> filteredEvents = allEvents.stream()
                .filter(e -> !e.getIsDeleted())
                .filter(e -> query.getUserId() == null || java.util.Objects.equals(e.getUserId(), query.getUserId()))
                .filter(e -> query.getCategory() == null || e.getCategory() == query.getCategory())
                .filter(e -> query.getPriority() == null || e.getPriority() == query.getPriority())
                .filter(e -> query.getStatus() == null || e.getStatus() == query.getStatus())
                .filter(e -> query.getAllDay() == null || java.util.Objects.equals(e.getAllDay(), query.getAllDay()))
                .filter(e -> {
                    if (query.getStartDate() != null) {
                        return e.getStartTime() != null && !e.getStartTime().isBefore(query.getStartDate());
                    }
                    return true;
                })
                .filter(e -> {
                    if (query.getEndDate() != null) {
                        return e.getStartTime() != null && !e.getStartTime().isAfter(query.getEndDate());
                    }
                    return true;
                })
                .filter(e -> {
                    if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
                        String kw = query.getKeyword().toLowerCase();
                        return (e.getEventTitle() != null && e.getEventTitle().toLowerCase().contains(kw))
                                || (e.getEventNotes() != null && e.getEventNotes().toLowerCase().contains(kw));
                    }
                    return true;
                })
                .sorted((a, b) -> {
                    // 已完成的事务排在最后
                    boolean aCompleted = a.getStatus() == EventStatusEnum.COMPLETED;
                    boolean bCompleted = b.getStatus() == EventStatusEnum.COMPLETED;
                    if (aCompleted && !bCompleted) return 1;
                    if (!aCompleted && bCompleted) return -1;
                    
                    if (a.getStartTime() == null && b.getStartTime() == null) return 0;
                    if (a.getStartTime() == null) return 1;
                    if (b.getStartTime() == null) return -1;
                    // 倒序排列，最新的在前
                    int cmp = b.getStartTime().compareTo(a.getStartTime());
                    if (cmp != 0) return cmp;
                    int pa = a.getPriority() != null ? a.getPriority().getLevel() : 99;
                    int pb = b.getPriority() != null ? b.getPriority().getLevel() : 99;
                    return Integer.compare(pa, pb);
                })
                .collect(Collectors.toList());

        int page = pageRequest.getPageNumber();
        int size = pageRequest.getPageSize();
        int fromIndex = Math.min(page * size, filteredEvents.size());
        int toIndex = Math.min(fromIndex + size, filteredEvents.size());

        List<PersonalEvent> pagedList = filteredEvents.subList(fromIndex, toIndex);
        return new PageResult<>(pagedList, pageRequest, (long) filteredEvents.size());
    }

    @Override
    public PersonalEvent saveEvent(PersonalEventModel eventModel) {
        log.info("========== 开始创建个人事务 ==========");
        log.info("请求数据 - 标题: {}, 用户ID: {}, 分类: {}, 优先级: {}, 状态: {}",
                eventModel.getEventTitle(), eventModel.getUserId(),
                eventModel.getCategory(), eventModel.getPriority(), eventModel.getStatus());
        log.info("时间信息 - 开始: {}, 结束: {}, 全天事件: {}, 地点: {}",
                eventModel.getStartTime(), eventModel.getEndTime(),
                eventModel.getAllDay(), eventModel.getLocation());
        log.info("提醒配置 - 提醒方式: {}, 提前分钟: {}, 重复类型: {}, 重复间隔: {}",
                eventModel.getReminderType(), eventModel.getReminderMinutesBefore(),
                eventModel.getRecurrenceType(), eventModel.getRecurrenceInterval());

        if (eventModel.getReminderType() == null || "NONE".equals(String.valueOf(eventModel.getReminderType()))) {
            log.info("提醒设置 - 事件【{}】未配置提醒，不会发送提醒通知", eventModel.getEventTitle());
        } else {
            log.info("提醒设置 - 事件【{}】已配置提醒: 方式={}, 提前{}分钟",
                    eventModel.getEventTitle(), eventModel.getReminderType(), eventModel.getReminderMinutesBefore());
        }

        if (eventModel.getStartTime() == null) {
            log.warn("提醒风险 - 事件【{}】未设置开始时间，提醒功能将无法计算触发时机", eventModel.getEventTitle());
        }

        PersonalEvent event = objectMapper.convertValue(eventModel, PersonalEvent.class);
        event.setReminderSent(false);
        event.setIsDeleted(false);

        log.info("转换后实体 - 提醒发送标志: {}, 逻辑删除: {}", event.getReminderSent(), event.getIsDeleted());

        PersonalEvent savedEvent = personalEventRepository.save(event);
        log.info("========== 个人事务创建成功 - ID: {}, 标题: {}, 提醒方式: {}, 提醒已发送: {} ==========",
                savedEvent.getEventId(), savedEvent.getEventTitle(),
                savedEvent.getReminderType(), savedEvent.getReminderSent());
        return savedEvent;
    }

    @Override
    public PersonalEvent updateEvent(PersonalEventModel eventModel) {
        log.info("========== 开始更新个人事务 - ID: {} ==========", eventModel.getEventId());

        PersonalEvent existingEvent = getEventById(eventModel.getEventId());
        if (existingEvent == null) {
            log.error("更新失败 - 事件ID: {} 不存在", eventModel.getEventId());
            return null;
        }

        log.info("更新前数据 - 标题: {}, 提醒方式: {}, 提醒已发送: {}, 开始时间: {}, 状态: {}",
                existingEvent.getEventTitle(), existingEvent.getReminderType(),
                existingEvent.getReminderSent(), existingEvent.getStartTime(), existingEvent.getStatus());

        log.info("更新请求 - 新标题: {}, 新分类: {}, 新优先级: {}, 新状态: {}",
                eventModel.getEventTitle(), eventModel.getCategory(),
                eventModel.getPriority(), eventModel.getStatus());
        log.info("更新请求 - 新开始: {}, 新结束: {}, 新地点: {}",
                eventModel.getStartTime(), eventModel.getEndTime(), eventModel.getLocation());
        log.info("更新请求 - 新提醒方式: {}, 新提前分钟: {}, 新重复类型: {}, 新重复间隔: {}",
                eventModel.getReminderType(), eventModel.getReminderMinutesBefore(),
                eventModel.getRecurrenceType(), eventModel.getRecurrenceInterval());

        boolean reminderChanged = !java.util.Objects.equals(existingEvent.getReminderType(), eventModel.getReminderType())
                || !java.util.Objects.equals(existingEvent.getReminderMinutesBefore(), eventModel.getReminderMinutesBefore())
                || !java.util.Objects.equals(existingEvent.getStartTime(), eventModel.getStartTime());

        if (reminderChanged) {
            log.warn("提醒变更检测 - 事件【{}】的提醒相关字段已变更，将重置提醒发送标志", eventModel.getEventTitle());
            log.warn("  旧值: 提醒方式={}, 提前分钟={}, 开始时间={}",
                    existingEvent.getReminderType(), existingEvent.getReminderMinutesBefore(), existingEvent.getStartTime());
            log.warn("  新值: 提醒方式={}, 提前分钟={}, 开始时间={}",
                    eventModel.getReminderType(), eventModel.getReminderMinutesBefore(), eventModel.getStartTime());
        }

        PersonalEvent event = objectMapper.convertValue(eventModel, PersonalEvent.class);
        event.setCreateTime(existingEvent.getCreateTime());
        event.setCreateBy(existingEvent.getCreateBy());

        if (reminderChanged) {
            event.setReminderSent(false);
            event.setLastReminderTime(null);
            log.info("已重置提醒状态 - 提醒已发送: false, 上次提醒时间: null");
        } else {
            event.setReminderSent(existingEvent.getReminderSent());
            event.setLastReminderTime(existingEvent.getLastReminderTime());
            log.info("保留提醒状态 - 提醒已发送: {}, 上次提醒时间: {}",
                    existingEvent.getReminderSent(), existingEvent.getLastReminderTime());
        }

        event.setIsDeleted(existingEvent.getIsDeleted());

        if (event.getReminderType() != null && event.getReminderSent() != null && !event.getReminderSent()) {
            log.info("提醒待发送 - 事件【{}】将在 {} (提前{}分钟) 触发提醒",
                    event.getEventTitle(), event.getStartTime(), event.getReminderMinutesBefore());
        }

        PersonalEvent updatedEvent = personalEventRepository.saveAndFlush(event);
        log.info("========== 个人事务更新成功 - ID: {}, 标题: {}, 提醒方式: {}, 提醒已发送: {} ==========",
                updatedEvent.getEventId(), updatedEvent.getEventTitle(),
                updatedEvent.getReminderType(), updatedEvent.getReminderSent());
        return updatedEvent;
    }

    @Override
    public void deleteEvent(Integer eventId) {
        PersonalEvent event = getEventById(eventId);
        if (event != null) {
            event.setIsDeleted(true);
            personalEventRepository.saveAndFlush(event);
        }
    }

    @Override
    public void completeEvent(Integer eventId) {
        log.info("========== 开始标记事件完成 - ID: {} ==========", eventId);
        PersonalEvent event = getEventById(eventId);
        if (event == null) {
            log.error("完成事件失败 - 事件ID: {} 不存在", eventId);
            return;
        }

        log.info("完成前状态 - 标题: {}, 原状态: {}, 提醒方式: {}, 提醒已发送: {}",
                event.getEventTitle(), event.getStatus(), event.getReminderType(), event.getReminderSent());

        event.setStatus(EventStatusEnum.COMPLETED);
        event.setCompleteTime(LocalDateTime.now());
        event.setReminderSent(true);

        log.info("完成后状态 - 状态: COMPLETED, 完成时间: {}, 提醒已发送: true", event.getCompleteTime());
        personalEventRepository.saveAndFlush(event);
        log.info("========== 事件完成标记成功 - ID: {}, 标题: {} ==========", eventId, event.getEventTitle());
    }

    @Override
    public List<PersonalEvent> getEventsByUserId(Integer userId) {
        return personalEventRepository.findByUserIdAndIsDeletedFalse(userId);
    }

    @Override
    public List<PersonalEvent> getEventsByDateRange(Integer userId, LocalDateTime start, LocalDateTime end) {
        return personalEventRepository.findByUserIdAndStartTimeBetweenAndIsDeletedFalse(userId, start, end);
    }

    @Override
    public List<PersonalEvent> getEventsByStatus(Integer userId, EventStatusEnum status) {
        return personalEventRepository.findByUserIdAndStatusAndIsDeletedFalse(userId, status);
    }

    @Override
    public List<PersonalEvent> getEventsByPriority(Integer userId, EventPriorityEnum priority) {
        return personalEventRepository.findByUserIdAndPriorityAndIsDeletedFalse(userId, priority);
    }

    @Override
    public List<PersonalEvent> getEventsByCategory(Integer userId, EventCategoryEnum category) {
        return personalEventRepository.findByUserIdAndCategoryAndIsDeletedFalse(userId, category);
    }

    @Override
    public List<PersonalEvent> getTodayEvents(Integer userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        return personalEventRepository.findByUserIdAndStartTimeBetweenAndIsDeletedFalse(userId, startOfDay, endOfDay);
    }

    @Override
    public List<PersonalEvent> getUpcomingEvents(Integer userId, int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(days);
        return personalEventRepository.findByUserIdAndStartTimeBetweenAndIsDeletedFalse(userId, now, future);
    }

    @Override
    public List<PersonalEvent> getOverdueEvents(Integer userId) {
        List<PersonalEvent> allEvents = personalEventRepository.findByUserIdAndIsDeletedFalse(userId);
        LocalDateTime now = LocalDateTime.now();
        return allEvents.stream()
                .filter(e -> e.getEndTime() != null && e.getEndTime().isBefore(now)
                        && e.getStatus() != EventStatusEnum.COMPLETED
                        && e.getStatus() != EventStatusEnum.CANCELLED)
                .collect(Collectors.toList());
    }

    @Override
    public List<PersonalEvent> getEventsNeedingReminder(LocalDateTime beforeTime) {
        return personalEventRepository.findByReminderSentFalseAndStartTimeBeforeAndIsDeletedFalse(beforeTime);
    }

    @Override
    public void markReminderSent(Integer eventId, LocalDateTime sentTime) {
        log.info("========== 标记提醒已发送 - 事件ID: {}, 发送时间: {} ==========", eventId, sentTime);
        PersonalEvent event = getEventById(eventId);
        if (event == null) {
            log.error("标记提醒失败 - 事件ID: {} 不存在", eventId);
            return;
        }

        log.info("标记前提醒状态 - 标题: {}, 已发送: {}, 上次发送时间: {}",
                event.getEventTitle(), event.getReminderSent(), event.getLastReminderTime());

        event.setReminderSent(true);
        event.setLastReminderTime(sentTime);

        log.info("标记后提醒状态 - 已发送: true, 本次发送时间: {}", sentTime);
        personalEventRepository.saveAndFlush(event);
        log.info("========== 提醒标记完成 - 事件ID: {}, 标题: {} ==========", eventId, event.getEventTitle());
    }

    @Override
    public long countByStatus(Integer userId, EventStatusEnum status) {
        return personalEventRepository.findByUserIdAndStatusAndIsDeletedFalse(userId, status).size();
    }

    @Override
    public long countByPriority(Integer userId, EventPriorityEnum priority) {
        return personalEventRepository.findByUserIdAndPriorityAndIsDeletedFalse(userId, priority).size();
    }

    @Override
    public long countByCategory(Integer userId, EventCategoryEnum category) {
        return personalEventRepository.findByUserIdAndCategoryAndIsDeletedFalse(userId, category).size();
    }
}