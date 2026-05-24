package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.config.page.PageResult;
import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.EventCategoryEnum;
import com.jinkang.blogservice.enumerate.EventPriorityEnum;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.model.PersonalEventModel;
import com.jinkang.blogservice.query.PersonalEventQuery;
import com.jinkang.blogservice.query.PageRequestApi;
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

    @ApiOperation(value = "获取事件详情")
    @GetMapping("/getEventById")
    public JsonResult<Object> getEventById(@RequestParam Integer eventId) {
        PersonalEvent event = personalEventService.getEventById(eventId);
        if (event == null) {
            return JsonResult.error("事件不存在");
        }
        return JsonResult.success(event);
    }

    @ApiOperation(value = "分页查询事件列表")
    @PostMapping("/list")
    public JsonResult<Object> listPage(@RequestBody @Valid PageRequestApi<PersonalEventQuery> pageRequest) {
        PersonalEventQuery query = pageRequest.getBody();
        
        // 如果没有传递 userId，则从 Shiro session 获取当前登录用户的 ID
        if (query.getUserId() == null) {
            String userName = (String) SecurityUtils.getSubject().getPrincipal();
            log.info("列表查询未传递 userId，从 Shiro 获取当前登录用户: {}", userName);
            if (userName != null) {
                User user = userService.getUserByUserName(userName);
                if (user != null) {
                    query.setUserId(user.getId());
                    log.info("查询到用户 ID: {}", user.getId());
                }
            }
        }
        
        PageResult<PersonalEvent> result = personalEventService.getEventPage(
                query,
                query.getPageRequest()
        );
        return JsonResult.success(result);
    }

    @ApiOperation(value = "创建事件")
    @PostMapping("/create")
    public JsonResult<Object> createEvent(@RequestBody @Valid PersonalEventModel event) {
        String userName = (String) SecurityUtils.getSubject().getPrincipal();
        log.info("创建事件，当前登录用户: {}", userName);
        event.setCreateBy(userName);
        
        // 设置 userId
        if (event.getUserId() == null && userName != null) {
            User user = userService.getUserByUserName(userName);
            if (user != null) {
                event.setUserId(user.getId());
                log.info("设置事件 userId: {}", user.getId());
            }
        }
        
        PersonalEvent resultEvent = personalEventService.saveEvent(event);
        if (resultEvent == null) {
            return JsonResult.error("创建事件失败");
        }
        return JsonResult.success(resultEvent);
    }

    @ApiOperation(value = "更新事件")
    @PostMapping("/update")
    public JsonResult<Object> updateEvent(@RequestBody @Valid PersonalEventModel event) {
        PersonalEvent resultEvent = personalEventService.updateEvent(event);
        if (resultEvent == null) {
            return JsonResult.error("更新事件失败");
        }
        return JsonResult.success(resultEvent);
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
    public JsonResult<Object> getUserEvents(@RequestParam Integer userId) {
        List<PersonalEvent> events = personalEventService.getEventsByUserId(userId);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按日期范围获取事件")
    @GetMapping("/dateRange")
    public JsonResult<Object> getEventsByDateRange(
            @RequestParam Integer userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        List<PersonalEvent> events = personalEventService.getEventsByDateRange(userId, start, end);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按状态获取事件")
    @GetMapping("/status/{status}")
    public JsonResult<Object> getEventsByStatus(@RequestParam Integer userId, @PathVariable EventStatusEnum status) {
        List<PersonalEvent> events = personalEventService.getEventsByStatus(userId, status);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按优先级获取事件")
    @GetMapping("/priority/{priority}")
    public JsonResult<Object> getEventsByPriority(@RequestParam Integer userId, @PathVariable EventPriorityEnum priority) {
        List<PersonalEvent> events = personalEventService.getEventsByPriority(userId, priority);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "按分类获取事件")
    @GetMapping("/category/{category}")
    public JsonResult<Object> getEventsByCategory(@RequestParam Integer userId, @PathVariable EventCategoryEnum category) {
        List<PersonalEvent> events = personalEventService.getEventsByCategory(userId, category);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取今日事件")
    @GetMapping("/today")
    public JsonResult<Object> getTodayEvents(@RequestParam Integer userId) {
        List<PersonalEvent> events = personalEventService.getTodayEvents(userId);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取即将到来的事件")
    @GetMapping("/upcoming")
    public JsonResult<Object> getUpcomingEvents(@RequestParam Integer userId, @RequestParam(defaultValue = "7") int days) {
        List<PersonalEvent> events = personalEventService.getUpcomingEvents(userId, days);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取逾期事件")
    @GetMapping("/overdue")
    public JsonResult<Object> getOverdueEvents(@RequestParam Integer userId) {
        List<PersonalEvent> events = personalEventService.getOverdueEvents(userId);
        return JsonResult.success(events);
    }

    @ApiOperation(value = "获取事件统计")
    @GetMapping("/statistics")
    public JsonResult<Object> getStatistics(@RequestParam(required = false) Integer userId) {
        // 如果没有传递 userId，则从 Shiro session 获取当前登录用户的 ID
        if (userId == null) {
            String userName = (String) SecurityUtils.getSubject().getPrincipal();
            log.info("未传递 userId，从 Shiro 获取当前登录用户: {}", userName);
            if (userName != null) {
                User user = userService.getUserByUserName(userName);
                log.info("UserService 查询结果: {}", user);
                if (user != null) {
                    userId = user.getId();
                    log.info("查询到用户 ID: {}, 用户名: {}", userId, user.getUserName());
                } else {
                    log.warn("未找到用户: {}", userName);
                }
            } else {
                log.warn("Shiro session 中没有用户信息");
            }
        } else {
            log.info("前端传递了 userId: {}", userId);
        }
        
        log.info("========== 获取事件统计, userId: {} ==========", userId);
        Map<String, Object> statistics = new HashMap<>();
        
        long pendingCount = personalEventService.countByStatus(userId, EventStatusEnum.PENDING);
        log.info("待处理(PENDING)数量: {}", pendingCount);
        statistics.put("pending", pendingCount);
        
        statistics.put("inProgress", personalEventService.countByStatus(userId, EventStatusEnum.IN_PROGRESS));
        statistics.put("completed", personalEventService.countByStatus(userId, EventStatusEnum.COMPLETED));
        statistics.put("overdue", personalEventService.getOverdueEvents(userId).size());
        statistics.put("urgent", personalEventService.countByPriority(userId, EventPriorityEnum.URGENT));
        statistics.put("high", personalEventService.countByPriority(userId, EventPriorityEnum.HIGH));
        statistics.put("medium", personalEventService.countByPriority(userId, EventPriorityEnum.MEDIUM));
        statistics.put("low", personalEventService.countByPriority(userId, EventPriorityEnum.LOW));
        statistics.put("work", personalEventService.countByCategory(userId, EventCategoryEnum.WORK));
        statistics.put("personal", personalEventService.countByCategory(userId, EventCategoryEnum.PERSONAL));
        statistics.put("health", personalEventService.countByCategory(userId, EventCategoryEnum.HEALTH));
        statistics.put("study", personalEventService.countByCategory(userId, EventCategoryEnum.STUDY));
        
        log.info("统计结果: {}", statistics);
        return JsonResult.success(statistics);
    }

    @ApiOperation(value = "获取日历视图数据")
    @GetMapping("/calendar")
    public JsonResult<Object> getCalendarEvents(
            @RequestParam Integer userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);
        List<PersonalEvent> events = personalEventService.getEventsByDateRange(userId, start, end);
        return JsonResult.success(events);
    }
}
