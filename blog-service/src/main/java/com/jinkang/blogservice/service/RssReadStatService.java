package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.RssArticle;
import com.jinkang.blogservice.entity.RssReadRecord;
import com.jinkang.blogservice.entity.RssReadStat;
import com.jinkang.blogservice.entity.RssSource;
import com.jinkang.blogservice.model.RssArticleModel;
import com.jinkang.blogservice.repository.RssArticleRepository;
import com.jinkang.blogservice.repository.RssReadRecordRepository;
import com.jinkang.blogservice.repository.RssReadStatRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class RssReadStatService {

    @Resource
    private RssReadRecordRepository rssReadRecordRepository;

    @Resource
    private RssReadStatRepository rssReadStatRepository;

    @Resource
    private RssArticleRepository rssArticleRepository;

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Transactional
    public void recordRead(Integer articleId, Integer readDurationSec, Integer scrollPercent) {
        try {
            Optional<RssArticle> articleOpt = rssArticleRepository.findById(articleId);
            if (!articleOpt.isPresent()) {
                return;
            }

            RssArticle article = articleOpt.get();

            // 获取来源名称：优先从文章取，为空则从订阅源取
            String sourceName = article.getSourceName();
            if ((sourceName == null || sourceName.isEmpty()) && article.getSourceId() != null) {
                sourceName = rssSourceRepository.findById(article.getSourceId())
                        .map(RssSource::getName).orElse(null);
            }

            RssReadRecord record = new RssReadRecord();
            record.setArticleId(articleId);
            record.setSourceId(article.getSourceId());
            record.setSourceName(sourceName);
            record.setArticleTitle(article.getTitle());
            record.setReadDurationSec(readDurationSec);
            record.setScrollPercent(scrollPercent);
            
            rssReadRecordRepository.save(record);
            
            updateDailyStat();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateDailyStat() {
        LocalDate today = LocalDate.now();
        RssReadStat stat = rssReadStatRepository.findByStatDate(today)
                .orElseGet(() -> {
                    RssReadStat newStat = new RssReadStat();
                    newStat.setStatDate(today);
                    return newStat;
                });

        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        Long totalRead = rssReadRecordRepository.countTotalRead(startOfDay, endOfDay);
        Long uniqueArticles = rssReadRecordRepository.countUniqueArticles(startOfDay, endOfDay);
        Long uniqueSources = rssReadRecordRepository.countUniqueSources(startOfDay, endOfDay);
        Long totalReadTime = rssReadRecordRepository.sumReadDuration(startOfDay, endOfDay);

        stat.setTotalRead(totalRead != null ? totalRead.intValue() : 0);
        stat.setUniqueArticles(uniqueArticles != null ? uniqueArticles.intValue() : 0);
        stat.setUniqueSources(uniqueSources != null ? uniqueSources.intValue() : 0);
        stat.setTotalReadTimeSec(totalReadTime != null ? totalReadTime : 0L);
        
        if (stat.getTotalRead() > 0 && stat.getTotalReadTimeSec() != null) {
            stat.setAvgReadTimeSec((int) (stat.getTotalReadTimeSec() / stat.getTotalRead()));
        }

        rssReadStatRepository.save(stat);
    }

    public Map<String, Object> getOverviewStats() {
        Map<String, Object> result = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        LocalDate monthAgo = today.minusDays(30);
        
        Long todayRead = getTotalReadForDate(today);
        Long weekRead = getTotalReadSince(weekAgo);
        Long monthRead = getTotalReadSince(monthAgo);
        Long todayReadTime = getTotalReadTimeForDate(today);
        Long weekReadTime = getTotalReadTimeSince(weekAgo);
        
        result.put("todayRead", todayRead);
        result.put("weekRead", weekRead);
        result.put("monthRead", monthRead);
        result.put("todayReadTime", todayReadTime);
        result.put("weekReadTime", weekReadTime);
        result.put("sourceStats", getSourceReadStats(weekAgo.atStartOfDay(), today.atTime(LocalTime.MAX)));
        result.put("dailyTrend", getDailyTrend(weekAgo, today));
        
        return result;
    }

    public List<Map<String, Object>> getDailyTrend(LocalDate startDate, LocalDate endDate) {
        List<RssReadStat> stats = rssReadStatRepository.findByDateRange(startDate, endDate);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (RssReadStat stat : stats) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", stat.getStatDate());
            item.put("count", stat.getTotalRead());
            item.put("time", stat.getTotalReadTimeSec());
            result.add(item);
        }
        
        return result;
    }

    public List<Map<String, Object>> getSourceReadStats(LocalDateTime startTime, LocalDateTime endTime) {
        return rssReadRecordRepository.getSourceReadStats(startTime, endTime);
    }

    private Long getTotalReadForDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return rssReadRecordRepository.countTotalRead(startOfDay, endOfDay);
    }

    private Long getTotalReadSince(LocalDate date) {
        Long total = rssReadStatRepository.getTotalReadSince(date);
        return total != null ? total : 0L;
    }

    private Long getTotalReadTimeForDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        Long time = rssReadRecordRepository.sumReadDuration(startOfDay, endOfDay);
        return time != null ? time : 0L;
    }

    private Long getTotalReadTimeSince(LocalDate date) {
        Long total = rssReadStatRepository.getTotalReadTimeSince(date);
        return total != null ? total : 0L;
    }
}
