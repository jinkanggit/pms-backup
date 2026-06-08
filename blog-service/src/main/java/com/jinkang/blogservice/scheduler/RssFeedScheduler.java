package com.jinkang.blogservice.scheduler;

import com.jinkang.blogservice.entity.RssSource;
import com.jinkang.blogservice.repository.RssArticleRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import com.jinkang.blogservice.service.RssFetchService;
import com.jinkang.blogservice.service.TaskExecutionLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * RSS定时抓取调度器
 * 每分钟检查一次，对到期的源提交抓取任务
 * 每天凌晨2点清理30天前的过期文章（不删除收藏的文章）
 */
@Component
@Slf4j
public class RssFeedScheduler {

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Resource
    private RssArticleRepository rssArticleRepository;

    @Resource
    private RssFetchService rssFetchService;

    @Resource
    private TaskExecutionLogService taskExecutionLogService;

    @Scheduled(fixedDelay = 60000)
    public void tick() {
        List<RssSource> enabledSources = rssSourceRepository.findByEnabled(true);
        if (enabledSources.isEmpty()) {
            return;
        }

        long startTime = System.currentTimeMillis();
        LocalDateTime now = LocalDateTime.now();
        int submitted = 0;

        try {
            for (RssSource source : enabledSources) {
                if (isDueForFetch(source, now)) {
                    rssFetchService.submitFetchTask(source.getId());
                    submitted++;
                }
            }

            if (submitted > 0) {
                log.info("RSS调度器：检查{}个源，提交{}个抓取任务", enabledSources.size(), submitted);
                long duration = System.currentTimeMillis() - startTime;
                taskExecutionLogService.logTaskExecution("RSS抓取", "RSS源定时抓取", duration, "SUCCESS",
                        "检查" + enabledSources.size() + "个RSS源，提交" + submitted + "个抓取任务", null);
            }
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            taskExecutionLogService.logTaskExecution("RSS抓取", "RSS源定时抓取", duration, "FAILED", null, e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldArticles() {
        log.info("开始清理过期RSS文章...");
        long startTime = System.currentTimeMillis();

        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
            long countBefore = rssArticleRepository.countOldArticles(cutoffDate);

            if (countBefore > 0) {
                int deleted = rssArticleRepository.deleteOldArticles(cutoffDate);
                long duration = System.currentTimeMillis() - startTime;
                log.info("RSS清理完成：清理{}篇30天前的过期文章（保留收藏文章）", deleted);
                taskExecutionLogService.logTaskExecution("RSS清理", "清理过期RSS文章", duration, "SUCCESS",
                        "清理了" + deleted + "篇30天前的文章（保留收藏文章）", null);
            } else {
                log.info("RSS清理：无过期文章需要清理");
            }
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("RSS清理失败", e);
            taskExecutionLogService.logTaskExecution("RSS清理", "清理过期RSS文章", duration, "FAILED", null, e.getMessage());
        }
    }

    /**
     * 判断源是否到了抓取时间
     */
    private boolean isDueForFetch(RssSource source, LocalDateTime now) {
        if (source.getLastFetchTime() == null) {
            return true;
        }
        int intervalMinutes = source.getFetchInterval() != null ? source.getFetchInterval() : 60;
        return source.getLastFetchTime().plusMinutes(intervalMinutes).isBefore(now);
    }
}
