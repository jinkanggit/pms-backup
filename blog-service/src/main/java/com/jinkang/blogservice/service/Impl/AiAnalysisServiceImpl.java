package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.Bookmark;
import com.jinkang.blogservice.entity.BookmarkTag;
import com.jinkang.blogservice.model.AiAnalysisResult;
import com.jinkang.blogservice.model.ChatMessage;
import com.jinkang.blogservice.model.ProgressInfo;
import com.jinkang.blogservice.repository.BookmarkRepository;
import com.jinkang.blogservice.repository.BookmarkTagRepository;
import com.jinkang.blogservice.service.AiAnalysisService;
import com.jinkang.blogservice.service.DeepSeekService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class AiAnalysisServiceImpl implements AiAnalysisService {

    private static final int MAX_CACHE_SIZE = 10000;

    @Resource
    private DeepSeekService deepSeekService;

    @Resource
    private BookmarkRepository bookmarkRepository;

    @Resource
    private BookmarkTagRepository bookmarkTagRepository;

    private final Map<String, AiAnalysisResult> aiResultCache = new ConcurrentHashMap<>();
    private volatile ProgressInfo aiProgress = ProgressInfo.idle();
    private final AtomicInteger aiCurrentIndex = new AtomicInteger(0);

    @Override
    @Async
    public void analyzeBookmarksAsync(List<Bookmark> bookmarks) {
        int total = bookmarks.size();
        aiCurrentIndex.set(0);
        aiProgress = ProgressInfo.running(0, total);
        log.info("开始异步AI分析 {} 个书签，当前缓存大小: {}", total, aiResultCache.size());
        int cacheHitCount = 0;
        int cacheMissCount = 0;
        
        for (Bookmark bookmark : bookmarks) {
            try {
                String normalizedUrl = normalizeUrl(bookmark.getUrl());
                if (aiResultCache.containsKey(normalizedUrl)) {
                    applyCachedResult(bookmark, aiResultCache.get(normalizedUrl));
                    cacheHitCount++;
                } else {
                    analyzeSingleBookmark(bookmark);
                    cacheMissCount++;
                }
                int current = aiCurrentIndex.incrementAndGet();
                aiProgress = ProgressInfo.running(current, total);
                Thread.sleep(500);
            } catch (Exception e) {
                log.error("AI分析书签失败，ID: {}, 错误: {}", bookmark.getId(), e.getMessage());
                aiCurrentIndex.incrementAndGet();
            }
        }
        aiProgress = ProgressInfo.completed(total);
        log.info("AI分析任务完成，缓存命中: {}, 缓存未命中: {}", cacheHitCount, cacheMissCount);
    }

    @Override
    @Transactional
    public void analyzeSingleBookmark(Bookmark bookmark) {
        if (!deepSeekService.isEnabled()) {
            log.warn("AI服务未启用，跳过分析");
            return;
        }

        String normalizedUrl = normalizeUrl(bookmark.getUrl());
        if (aiResultCache.containsKey(normalizedUrl)) {
            applyCachedResult(bookmark, aiResultCache.get(normalizedUrl));
            return;
        }

        String prompt = buildAnalysisPrompt(bookmark);
        String result = callAi(prompt);

        if (result != null && !result.isEmpty()) {
            AiAnalysisResult analysisResult = parseAiResult(result);
            if (analysisResult != null) {
                aiResultCache.put(normalizedUrl, analysisResult);
                if (aiResultCache.size() > MAX_CACHE_SIZE) {
                    evictOldestCache();
                }
                applyAnalysisResult(bookmark, analysisResult);
            }
        }
    }

    @Override
    public void clearCache() {
        aiResultCache.clear();
        log.info("AI分析缓存已清空");
    }

    @Override
    public int getCacheSize() {
        return aiResultCache.size();
    }

    @Override
    public Map<String, Object> getCacheInfo() {
        Map<String, Object> info = new ConcurrentHashMap<>();
        info.put("cacheSize", aiResultCache.size());
        info.put("maxCacheSize", MAX_CACHE_SIZE);
        return info;
    }

    @Override
    public ProgressInfo getAiProgress() {
        return aiProgress;
    }

    private String normalizeUrl(String url) {
        if (url == null) return "";
        String normalized = url.trim().toLowerCase();
        if (normalized.startsWith("http://")) {
            normalized = normalized.substring(7);
        } else if (normalized.startsWith("https://")) {
            normalized = normalized.substring(8);
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String buildAnalysisPrompt(Bookmark bookmark) {
        return String.format(
                "请根据以下书签信息进行分析：\n" +
                "标题：%s\n" +
                "URL：%s\n\n" +
                "请完成以下任务：\n" +
                "1. 生成一段简短的中文说明（50字以内），描述该网页的主要用途\n" +
                "2. 推荐3个相关的分类标签（用逗号分隔）\n\n" +
                "请严格按照以下格式返回：\n" +
                "说明：[说明内容]\n" +
                "标签：[标签1],[标签2],[标签3]",
                bookmark.getTitle() != null ? bookmark.getTitle() : "无标题",
                bookmark.getUrl()
        );
    }

    private String callAi(String prompt) {
        try {
            List<ChatMessage> messages = new ArrayList<>();
            ChatMessage message = new ChatMessage();
            message.setRole("user");
            message.setContent(prompt);
            messages.add(message);

            return deepSeekService.chat(messages);
        } catch (Exception e) {
            log.error("调用AI接口失败: {}", e.getMessage());
            return null;
        }
    }

    private AiAnalysisResult parseAiResult(String result) {
        try {
            String[] lines = result.split("\n");
            String description = "";
            String tagsStr = "";

            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("说明：") || line.startsWith("说明:")) {
                    description = line.substring(line.indexOf("：") != -1 ? line.indexOf("：") + 1 : line.indexOf(":") + 1).trim();
                } else if (line.startsWith("标签：") || line.startsWith("标签:")) {
                    tagsStr = line.substring(line.indexOf("：") != -1 ? line.indexOf("：") + 1 : line.indexOf(":") + 1).trim();
                }
            }

            if (description.isEmpty() && !result.contains("标签")) {
                description = result.length() > 100 ? result.substring(0, 100) : result;
            }

            List<String> tags = new ArrayList<>();
            if (!tagsStr.isEmpty()) {
                String[] tagArray = tagsStr.split("[,，]");
                for (String tag : tagArray) {
                    String tagName = tag.trim();
                    if (!tagName.isEmpty()) {
                        tags.add(tagName);
                    }
                }
            }

            AiAnalysisResult analysisResult = new AiAnalysisResult();
            analysisResult.setDescription(description);
            analysisResult.setTags(tags);
            return analysisResult;
        } catch (Exception e) {
            log.error("解析AI结果失败: {}", e.getMessage());
            return null;
        }
    }

    @Transactional
    protected void applyCachedResult(Bookmark bookmark, AiAnalysisResult cachedResult) {
        bookmark.setAiDescription(cachedResult.getDescription());
        bookmark.setAiAnalyzed(true);
        bookmarkRepository.save(bookmark);

        if (cachedResult.getTags() != null && !cachedResult.getTags().isEmpty()) {
            bookmarkTagRepository.deleteByBookmarkId(bookmark.getId());
            List<BookmarkTag> tagEntities = new ArrayList<>();
            for (String tagName : cachedResult.getTags()) {
                BookmarkTag tagEntity = new BookmarkTag();
                tagEntity.setBookmarkId(bookmark.getId());
                tagEntity.setTagName(tagName);
                tagEntities.add(tagEntity);
            }
            if (!tagEntities.isEmpty()) {
                bookmarkTagRepository.saveAll(tagEntities);
            }
        }
        log.debug("书签 {} 使用缓存结果", bookmark.getId());
    }

    @Transactional
    protected void applyAnalysisResult(Bookmark bookmark, AiAnalysisResult analysisResult) {
        bookmark.setAiDescription(analysisResult.getDescription());
        bookmark.setAiAnalyzed(true);
        bookmarkRepository.save(bookmark);

        if (analysisResult.getTags() != null && !analysisResult.getTags().isEmpty()) {
            bookmarkTagRepository.deleteByBookmarkId(bookmark.getId());
            List<BookmarkTag> tagEntities = new ArrayList<>();
            for (String tagName : analysisResult.getTags()) {
                BookmarkTag tagEntity = new BookmarkTag();
                tagEntity.setBookmarkId(bookmark.getId());
                tagEntity.setTagName(tagName);
                tagEntities.add(tagEntity);
            }
            if (!tagEntities.isEmpty()) {
                bookmarkTagRepository.saveAll(tagEntities);
            }
        }
        log.info("书签 {} AI分析完成", bookmark.getId());
    }

    private void evictOldestCache() {
        if (!aiResultCache.isEmpty()) {
            String oldestKey = aiResultCache.keySet().iterator().next();
            aiResultCache.remove(oldestKey);
            log.debug("缓存已满，移除最旧条目: {}", oldestKey);
        }
    }
}
