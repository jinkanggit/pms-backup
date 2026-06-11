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

/**
 * 定时任务配置类
 * 支持从数据库动态加载定时任务配置，实现可配置的定时任务调度
 * author: Jinking
 */
@Configuration
@EnableScheduling
public class ScheduledTaskConfiguration implements SchedulingConfigurer {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskConfiguration.class);

    /**
     * 定时任务配置仓库
     */
    @Resource
    private ScheduledTaskConfigRepository configRepository;

    /**
     * 定时任务服务
     */
    @Resource
    private ScheduledTaskService scheduledTaskService;

    /**
     * 任务执行日志服务
     */
    @Resource
    private TaskExecutionLogService taskExecutionLogService;

    /**
     * 任务注册器
     */
    private ScheduledTaskRegistrar taskRegistrar;

    /**
     * 当前运行的定时任务
     */
    private ScheduledFuture<?> currentTask;

    /**
     * 配置任务注册器
     *
     * @param taskRegistrar 任务注册器
     */
    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        this.taskRegistrar = taskRegistrar;
        log.info("ScheduledTaskRegistrar 已配置，等待应用就绪后注册任务");
    }

    /**
     * 应用完全启动后再从数据库加载并注册定时任务
     * 使用ApplicationReadyEvent确保所有Bean都已初始化完成
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("应用已就绪，开始注册定时任务");
        scheduleTaskFromDatabase();
    }

    /**
     * 从数据库加载配置并注册定时任务
     * 支持动态更新任务配置，无需重启应用
     */
    public synchronized void scheduleTaskFromDatabase() {
        if (taskRegistrar == null || taskRegistrar.getScheduler() == null) {
            log.warn("TaskScheduler 尚未就绪，无法注册任务");
            return;
        }

        // 获取数据库中的第一个任务配置
        Optional<ScheduledTaskConfig> configOpt = configRepository.findTopByOrderByIdAsc();
        if (!configOpt.isPresent()) {
            log.info("数据库无定时任务配置，跳过注册");
            return;
        }

        ScheduledTaskConfig config = configOpt.get();

        // 先取消已有任务，避免重复调度
        cancelCurrentTask();

        // 检查任务是否启用
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            log.info("定时任务已禁用，跳过调度注册");
            return;
        }

        // 获取Cron表达式，为空则使用默认值
        String cronExpression = config.getCronExpression();
        if (cronExpression == null || cronExpression.trim().isEmpty()) {
            log.warn("Cron表达式为空，使用默认每天早上8点");
            cronExpression = "0 0 8 * * ?";
        }

        log.info("注册定时任务: taskName={}, cron={}", config.getTaskName(), cronExpression);

        // 注册定时任务
        currentTask = taskRegistrar.getScheduler().schedule(
                () -> {
                    log.info("定时任务触发: {}", config.getTaskName());
                    long startTime = System.currentTimeMillis();
                    try {
                        // 执行定时任务
                        scheduledTaskService.executeScheduledTask();
                        long duration = System.currentTimeMillis() - startTime;
                        // 记录成功日志
                        taskExecutionLogService.logTaskExecution("邮件推送", "每日邮件推送", duration, "SUCCESS", "邮件推送完成", null);
                    } catch (Exception e) {
                        long duration = System.currentTimeMillis() - startTime;
                        // 记录失败日志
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