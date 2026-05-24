package com.jinkang.blogservice.scheduler;

import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.entity.User;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.enumerate.ReminderTypeEnum;
import com.jinkang.blogservice.repository.UserRepository;
import com.jinkang.blogservice.service.PersonalEventService;
import com.jinkang.blogservice.service.ReminderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class ReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);

    @Resource
    private PersonalEventService personalEventService;

    @Resource
    private ReminderService reminderService;

    @Resource
    private UserRepository userRepository;

    @Scheduled(fixedRate = 60000)
    public void checkAndSendReminders() {
        log.debug("========== 定时检查待发送提醒 ==========");

        LocalDateTime now = LocalDateTime.now();
        List<PersonalEvent> eventsNeedingReminder = personalEventService.getEventsNeedingReminder(now.plusMinutes(30));

        for (PersonalEvent event : eventsNeedingReminder) {
            if (shouldSendReminder(event, now)) {
                User user = userRepository.findById(event.getUserId()).orElse(null);
                if (user != null) {
                    try {
                        log.info("准备发送提醒 - 事件ID: {}, 事件标题: {}, 开始时间: {}",
                                event.getEventId(), event.getEventTitle(), event.getStartTime());
                        reminderService.sendReminder(event, user);
                        personalEventService.markReminderSent(event.getEventId(), LocalDateTime.now());
                        log.info("提醒已发送并标记 - 事件ID: {}", event.getEventId());
                    } catch (Exception e) {
                        log.error("发送提醒失败 - 事件ID: {}, 错误: {}", event.getEventId(), e.getMessage());
                    }
                }
            }
        }
    }

    private boolean shouldSendReminder(PersonalEvent event, LocalDateTime now) {
        if (event.getReminderType() == null || event.getReminderType() == ReminderTypeEnum.NONE) {
            return false;
        }

        if (event.getStatus() == EventStatusEnum.COMPLETED ||
                event.getStatus() == EventStatusEnum.CANCELLED) {
            return false;
        }

        if (event.getReminderSent() != null && event.getReminderSent()) {
            return false;
        }

        if (event.getStartTime() == null) {
            return false;
        }

        int minutesBefore = event.getReminderMinutesBefore() != null ? event.getReminderMinutesBefore() : 30;
        LocalDateTime reminderTime = event.getStartTime().minusMinutes(minutesBefore);

        return now.isAfter(reminderTime) && now.isBefore(event.getStartTime());
    }

    @Scheduled(cron = "0 0 0 * * ?")
    public void dailyOverdueCheck() {
        log.info("========== 每日逾期检查任务 ==========");
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            List<PersonalEvent> overdueEvents = personalEventService.getOverdueEvents(user.getId());
            for (PersonalEvent event : overdueEvents) {
                if (event.getStatus() != EventStatusEnum.COMPLETED &&
                        event.getStatus() != EventStatusEnum.CANCELLED) {
                    log.warn("检测到逾期事件 - 用户ID: {}, 事件ID: {}, 事件标题: {}, 截止时间: {}",
                            user.getId(), event.getEventId(), event.getEventTitle(), event.getEndTime());
                }
            }
        }
        log.info("========== 每日逾期检查完成 ==========");
    }
}
