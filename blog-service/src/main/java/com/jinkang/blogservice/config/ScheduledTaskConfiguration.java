package com.jinkang.blogservice.config;

import com.jinkang.blogservice.entity.ScheduledTaskConfig;
import com.jinkang.blogservice.repository.ScheduledTaskConfigRepository;
import com.jinkang.blogservice.service.ScheduledTaskService;
import com.jinkang.blogservice.service.TaskExecutionLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;

import javax.annotation.Resource;
import java.util.Optional;
import java.util.concurrent.ScheduledFuture;

@Configuration
@EnableScheduling
public class ScheduledTaskConfiguration implements SchedulingConfigurer {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskConfiguration.class);

    @Resource
    private ScheduledTaskConfigRepository configRepository;

    @Resource
    private ScheduledTaskService scheduledTaskService;

    @Resource
    private TaskExecutionLogService taskExecutionLogService;

    private ScheduledTaskRegistrar taskRegistrar;
    private ScheduledFuture<?> currentTask;

    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        this.taskRegistrar = taskRegistrar;
        log.info("ScheduledTaskRegistrar 已配置，等待应用就绪后注册任务");
    }

    /**
     * 应用完全启动后再从数据库加载并注册定时任务
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("应用已就绪，开始注册定时任务");
        scheduleTaskFromDatabase();
    }

    /**
     * 从数据库加载配置并注册定时任务
     */
    public synchronized void scheduleTaskFromDatabase() {
        if (taskRegistrar == null || taskRegistrar.getScheduler() == null) {
            log.warn("TaskScheduler 尚未就绪，无法注册任务");
            return;
        }

        Optional<ScheduledTaskConfig> configOpt = configRepository.findTopByOrderByIdAsc();
        if (!configOpt.isPresent()) {
            log.info("数据库无定时任务配置，跳过注册");
            return;
        }

        ScheduledTaskConfig config = configOpt.get();

        // 先取消已有任务
        cancelCurrentTask();

        if (!Boolean.TRUE.equals(config.getEnabled())) {
            log.info("定时任务已禁用，跳过调度注册");
            return;
        }

        String cronExpression = config.getCronExpression();
        if (cronExpression == null || cronExpression.trim().isEmpty()) {
            log.warn("Cron表达式为空，使用默认每天早上8点");
            cronExpression = "0 0 8 * * ?";
        }

        log.info("注册定时任务: taskName={}, cron={}", config.getTaskName(), cronExpression);

        currentTask = taskRegistrar.getScheduler().schedule(
                () -> {
                    log.info("定时任务触发: {}", config.getTaskName());
                    long startTime = System.currentTimeMillis();
                    try {
                        scheduledTaskService.executeScheduledTask();
                        long duration = System.currentTimeMillis() - startTime;
                        taskExecutionLogService.logTaskExecution("邮件推送", "每日邮件推送", duration, "SUCCESS", "邮件推送完成", null);
                    } catch (Exception e) {
                        long duration = System.currentTimeMillis() - startTime;
                        taskExecutionLogService.logTaskExecution("邮件推送", "每日邮件推送", duration, "FAILED", null, e.getMessage());
                    }
                },
                new CronTrigger(cronExpression)
        );
    }

    /**
     * 取消当前定时任务
     */
    public synchronized void cancelCurrentTask() {
        if (currentTask != null && !currentTask.isCancelled()) {
            currentTask.cancel(false);
            log.info("已取消当前定时任务");
            currentTask = null;
        }
    }
}