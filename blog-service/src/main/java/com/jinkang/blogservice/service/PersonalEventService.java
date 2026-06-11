package com.jinkang.blogservice.service;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.model.PersonalEventModel;
import com.jinkang.blogservice.query.PersonalEventQuery;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.enumerate.EventPriorityEnum;
import com.jinkang.blogservice.enumerate.EventCategoryEnum;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 个人事件服务接口
 * 提供个人事件的CRUD操作及各类查询功能
 * author: Jinking
 */
public interface PersonalEventService {

    /**
     * 根据ID获取事件详情
     *
     * @param eventId 事件ID
     * @return 事件实体
     */
    PersonalEvent getEventById(Integer eventId);

    /**
     * 分页查询事件列表
     *
     * @param query       查询条件
     * @param pageRequest 分页请求
     * @return 分页结果
     */
    PageResult<PersonalEvent> getEventPage(PersonalEventQuery query, PageRequest pageRequest);

    /**
     * 创建新事件
     *
     * @param event 事件模型
     * @return 创建的事件实体
     */
    PersonalEvent saveEvent(PersonalEventModel event);

    /**
     * 更新事件
     *
     * @param event 事件模型
     * @return 更新后的事件实体
     */
    PersonalEvent updateEvent(PersonalEventModel event);

    /**
     * 删除事件
     *
     * @param eventId 事件ID
     */
    void deleteEvent(Integer eventId);

    /**
     * 完成事件
     *
     * @param eventId 事件ID
     */
    void completeEvent(Integer eventId);

    /**
     * 根据用户ID获取事件列表
     *
     * @param userId 用户ID
     * @return 事件列表
     */
    List<PersonalEvent> getEventsByUserId(Integer userId);

    /**
     * 根据日期范围获取事件列表
     *
     * @param userId 用户ID
     * @param start  开始时间
     * @param end    结束时间
     * @return 事件列表
     */
    List<PersonalEvent> getEventsByDateRange(Integer userId, LocalDateTime start, LocalDateTime end);

    /**
     * 根据状态获取事件列表
     *
     * @param userId 用户ID
     * @param status 事件状态
     * @return 事件列表
     */
    List<PersonalEvent> getEventsByStatus(Integer userId, EventStatusEnum status);

    /**
     * 根据优先级获取事件列表
     *
     * @param userId   用户ID
     * @param priority 优先级
     * @return 事件列表
     */
    List<PersonalEvent> getEventsByPriority(Integer userId, EventPriorityEnum priority);

    /**
     * 根据分类获取事件列表
     *
     * @param userId   用户ID
     * @param category 分类
     * @return 事件列表
     */
    List<PersonalEvent> getEventsByCategory(Integer userId, EventCategoryEnum category);

    /**
     * 获取今日事件
     *
     * @param userId 用户ID
     * @return 事件列表
     */
    List<PersonalEvent> getTodayEvents(Integer userId);

    /**
     * 获取即将到来的事件
     *
     * @param userId 用户ID
     * @param days   未来天数
     * @return 事件列表
     */
    List<PersonalEvent> getUpcomingEvents(Integer userId, int days);

    /**
     * 获取逾期事件
     *
     * @param userId 用户ID
     * @return 事件列表
     */
    List<PersonalEvent> getOverdueEvents(Integer userId);

    /**
     * 获取需要提醒的事件
     *
     * @param beforeTime 提醒时间阈值
     * @return 事件列表
     */
    List<PersonalEvent> getEventsNeedingReminder(LocalDateTime beforeTime);

    /**
     * 标记提醒已发送
     *
     * @param eventId  事件ID
     * @param sentTime 发送时间
     */
    void markReminderSent(Integer eventId, LocalDateTime sentTime);

    /**
     * 根据状态统计事件数量
     *
     * @param userId 用户ID
     * @param status 状态
     * @return 数量
     */
    long countByStatus(Integer userId, EventStatusEnum status);

    /**
     * 根据优先级统计事件数量
     *
     * @param userId   用户ID
     * @param priority 优先级
     * @return 数量
     */
    long countByPriority(Integer userId, EventPriorityEnum priority);

    /**
     * 根据分类统计事件数量
     *
     * @param userId   用户ID
     * @param category 分类
     * @return 数量
     */
    long countByCategory(Integer userId, EventCategoryEnum category);
}
