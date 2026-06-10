package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.EventSubTask;
import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.EventCategoryEnum;
import com.jinkang.blogservice.enumerate.EventPriorityEnum;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.model.PersonalEventModel;
import com.jinkang.blogservice.query.PersonalEventQuery;
import com.jinkang.blogservice.query.PageRequestApi;
import com.jinkang.blogservice.repository.EventSubTaskRepository;
import com.jinkang.blogservice.service.PersonalEventService;
import com.jinkang.blogservice.service.UserService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.shiro.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "个人事务管理")
@RestController
@RequestMapping("/event")
public class PersonalEventController {

    private static final Logger log = LoggerFactory.getLogger(PersonalEventController.class);

    @Resource
    PersonalEventService personalEventService;

    @Resource
    UserService userService;

    @Resource
    EventSubTaskRepository eventSubTaskRepository;

    @Resource
    com.jinkang.blogservice.repository.PersonalEventRepository personalEventRepository;

    /**
     * 从Shiro会话中获取当前登录用户ID，防止IDOR攻击
     */
    private Integer getCurrentUserId() {
        String username = (String) SecurityUtils.getSubject().getPrincipal();
        if (username == null) return null;
        User user = userService.getUserByUserName(username);
        return user != null ? user.getId() : null;
    }

    @ApiOperation(value = "获取事件详情")
    @GetMapping("/getEventById")
    public JsonResult<Object> getEventById(@RequestParam Integer eventId) {
        PersonalEvent event = personalEventService.getEventById(eventId);
        if (event == null) {
            return JsonResult.error("事件不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("event", event);
        result.put("subTasks", eventSubTaskRepository.findByEventIdOrderBySortOrderAsc(eventId));
        return JsonResult.success(result);
    }

    @ApiOperation(value = "分页查询事件列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<PersonalEventQuery> pageRequest) {
        PersonalEventQuery query = pageRequest.getBody();
        PageResult<PersonalEvent> result = personalEventService.getEventPage(
                query,
                query.getPageRequest()
        );
        return JsonResult.success(result);
    }

    @ApiOperation(value = "创建事件")
    @PostMapping("/create")
    @org.springframework.transaction.annotation.Transactional
    public JsonResult<Object> createEvent(@RequestBody @Valid PersonalEventModel event) {
        log.info("========== 创建事件开始 ==========");
        String userName = (String) SecurityUtils.getSubject().getPrincipal();
        log.info("当前登录用户: {}", userName);
        event.setCreateBy(userName);
        
        // 设置 userId
        if (event.getUserId() == null && userName != null) {
            User user = userService.getUserByUserName(userName);
            if (user != null) {
                event.setUserId(user.getId());
                log.info("设置事件 userId: {}", user.getId());
            }
        }
        
        log.info("事件标题: {}", event.getEventTitle());
        log.info("子任务数量: {}", event.getSubTasks() != null ? event.getSubTasks().size() : 0);
        if (event.getSubTasks() != null) {
            for (int i = 0; i < event.getSubTasks().size(); i++) {
                PersonalEventModel.SubTaskItem item = event.getSubTasks().get(i);
                log.info("子任务[{}]: title={}, completed={}, sortOrder={}", i, item.getTitle(), item.getCompleted(), item.getSortOrder());
            }
        }
        
        PersonalEvent resultEvent = personalEventService.saveEvent(event);
        if (resultEvent == null) {
            log.error("创建事件失败: saveEvent 返回 null");
            return JsonResult.error("创建事件失败");
        }
        log.info("事件创建成功, eventId={}", resultEvent.getEventId());

        // 保存子任务
        saveSubTasks(resultEvent.getEventId(), event.getSubTasks());
        log.info("子任务保存完成");

        log.info("========== 创建事件结束 ==========");
        return JsonResult.success(resultEvent);
    }

    @ApiOperation(value = "更新事件")
    @PostMapping("/update")
    @org.springframework.transaction.annotation.Transactional
    public JsonResult<Object> updateEvent(@RequestBody @Valid PersonalEventModel event) {
        PersonalEvent resultEvent = personalEventService.updateEvent(event);
        if (resultEvent == null) {
            return JsonResult.error("更新事件失败");
        }

        // 更新子任务：先删除旧的，再保存新的
        eventSubTaskRepository.deleteByEventId(event.getEventId());
        saveSubTasks(event.getEventId(), event.getSubTasks());

        return JsonResult.success(resultEvent);
    }

    @ApiOperation(value = "更新事件时间（拖拽）")
    @PostMapping("/updateTime")
    public JsonResult<Object> updateEventTime(@RequestBody Map<String, Object> params) {
        Integer eventId = (Integer) params.get("eventId");
        String startTime = (String) params.get("startTime");
        String endTime = (String) params.get("endTime");

        if (eventId == null) {
            return JsonResult.error("事件ID不能为空");
        }

        PersonalEvent event = personalEventService.getEventById(eventId);
        if (event == null) {
            return JsonResult.error("事件不存在");
        }

        if (startTime != null) {
            event.setStartTime(java.time.LocalDateTime.parse(startTime, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (endTime != null) {
            event.setEndTime(java.time.LocalDateTime.parse(endTime, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        PersonalEvent result = personalEventRepository.saveAndFlush(event);
        return JsonResult.success(result);
    }

    private void saveSubTasks(Integer eventId, List<PersonalEventModel.SubTaskItem> subTasks) {
        if (subTasks == null || subTasks.isEmpty()) return;
        for (int i = 0; i < subTasks.size(); i++) {
            PersonalEventModel.SubTaskItem item = subTasks.get(i);
            if (item.getTitle() == null || item.getTitle().trim().isEmpty()) continue;
            EventSubTask subTask = new EventSubTask();
            subTask.setEventId(eventId);
            subTask.setTitle(item.getTitle().trim());
            subTask.setCompleted(item.getCompleted() != null ? item.getCompleted() : false);
            subTask.setSortOrder(i);
            eventSubTaskRepository.save(subTask);
        }
    }

    @ApiOperation(value = "删除事件")
    @PostMapping("/delete")
    public JsonResult<Object> deleteEvent(@RequestParam Integer eventId) {
        personalEventService.deleteEvent(eventId);
        return JsonResult.success();
    }

    @ApiOperation(value = "完成事件")
    @PostMapping("/complete")
    public JsonResult<Object> completeEvent(@RequestParam Integer eventId) {
        personalEventService.completeEvent(eventId);
        return JsonResult.success();
    }

    @ApiOperation(value = "获取用户所有事件")
    @GetMapping("/user/events")
    public JsonResult<Object> getUserEvents(@RequestParam(required = false) Integer userId) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getEventsByUserId(currentUserId);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按日期范围获取事件")
    @GetMapping("/dateRange")
    public JsonResult<Object> getEventsByDateRange(
            @RequestParam(required = false) Integer userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Integer currentUserId = getCurrentUserId();
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        List<PersonalEvent> events = personalEventService.getEventsByDateRange(currentUserId, start, end);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按状态获取事件")
    @GetMapping("/status/{status}")
    public JsonResult<Object> getEventsByStatus(@RequestParam(required = false) Integer userId, @PathVariable EventStatusEnum status) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getEventsByStatus(currentUserId, status);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按优先级获取事件")
    @GetMapping("/priority/{priority}")
    public JsonResult<Object> getEventsByPriority(@RequestParam(required = false) Integer userId, @PathVariable EventPriorityEnum priority) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getEventsByPriority(currentUserId, priority);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按分类获取事件")
    @GetMapping("/category/{category}")
    public JsonResult<Object> getEventsByCategory(@RequestParam(required = false) Integer userId, @PathVariable EventCategoryEnum category) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getEventsByCategory(currentUserId, category);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取今日事件")
    @GetMapping("/today")
    public JsonResult<Object> getTodayEvents(@RequestParam(required = false) Integer userId) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getTodayEvents(currentUserId);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取即将到来的事件")
    @GetMapping("/upcoming")
    public JsonResult<Object> getUpcomingEvents(@RequestParam(required = false) Integer userId, @RequestParam(defaultValue = "7") int days) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getUpcomingEvents(currentUserId, days);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取逾期事件")
    @GetMapping("/overdue")
    public JsonResult<Object> getOverdueEvents(@RequestParam(required = false) Integer userId) {
        Integer currentUserId = getCurrentUserId();
        List<PersonalEvent> events = personalEventService.getOverdueEvents(currentUserId);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取事件统计")
    @GetMapping("/statistics")
    public JsonResult<Object> getStatistics() {
        Integer currentUserId = getCurrentUserId();
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("pending", personalEventService.countByStatus(currentUserId, EventStatusEnum.PENDING));
        statistics.put("inProgress", personalEventService.countByStatus(currentUserId, EventStatusEnum.IN_PROGRESS));
        statistics.put("completed", personalEventService.countByStatus(currentUserId, EventStatusEnum.COMPLETED));
        statistics.put("overdue", personalEventService.getOverdueEvents(currentUserId).size());
        statistics.put("urgent", personalEventService.countByPriority(currentUserId, EventPriorityEnum.URGENT));
        statistics.put("high", personalEventService.countByPriority(currentUserId, EventPriorityEnum.HIGH));
        statistics.put("medium", personalEventService.countByPriority(currentUserId, EventPriorityEnum.MEDIUM));
        statistics.put("low", personalEventService.countByPriority(currentUserId, EventPriorityEnum.LOW));
        statistics.put("work", personalEventService.countByCategory(currentUserId, EventCategoryEnum.WORK));
        statistics.put("personal", personalEventService.countByCategory(currentUserId, EventCategoryEnum.PERSONAL));
        statistics.put("health", personalEventService.countByCategory(currentUserId, EventCategoryEnum.HEALTH));
        statistics.put("study", personalEventService.countByCategory(currentUserId, EventCategoryEnum.STUDY));
        return JsonResult.success(statistics);
    }

    @ApiOperation(value = "获取日历视图数据")
    @GetMapping("/calendar")
    public JsonResult<Object> getCalendarEvents(
            @RequestParam(required = false) Integer userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Integer currentUserId = getCurrentUserId();
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        List<PersonalEvent> events = personalEventService.getEventsByDateRange(currentUserId, start, end);
        return JsonResult.success(events);
    }
}
