package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.RssArticle;
import com.jinkang.blogservice.entity.RssSource;
import com.jinkang.blogservice.model.RssFeedMetaModel;
import com.jinkang.blogservice.model.RssFetchResultModel;
import com.jinkang.blogservice.repository.RssArticleRepository;
import com.jinkang.blogservice.repository.RssSourceRepository;
import com.jinkang.blogservice.service.RssFetchService;
import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEnclosure;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class RssFetchServiceImpl implements RssFetchService {

    private static final int MAX_CONCURRENT = 5;
    private static final Pattern IMG_PATTERN = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    @Resource
    private RssSourceRepository rssSourceRepository;

    @Resource
    private RssArticleRepository rssArticleRepository;

    @Value("${rss.fetch.connect-timeout-seconds:15}")
    private int connectTimeout;

    @Value("${rss.fetch.read-timeout-seconds:30}")
    private int readTimeout;

    @Value("${rss.fetch.max-entries-per-feed:200}")
    private int maxEntriesPerFeed;

    private final ExecutorService executorService = new ThreadPoolExecutor(
            3,
            MAX_CONCURRENT,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(100),
            new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "rss-fetch-" + threadNumber.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    private final ConcurrentHashMap<Integer, Boolean> runningTasks = new ConcurrentHashMap<>();

    @Override
    public void submitFetchTask(Integer sourceId) {
        if (runningTasks.putIfAbsent(sourceId, Boolean.TRUE) != null) {
            log.debug("RSS源 {} 正在抓取中，跳过", sourceId);
            return;
        }
        executorService.submit(() -> {
            try {
                fetchSource(sourceId);
            } finally {
                runningTasks.remove(sourceId);
            }
        });
    }

    @Override
    public RssFetchResultModel fetchSource(Integer sourceId) {
        Optional<RssSource> sourceOpt = rssSourceRepository.findById(sourceId);
        if (!sourceOpt.isPresent()) {
            RssFetchResultModel result = new RssFetchResultModel();
            result.setErrorMessage("订阅源不存在");
            return result;
        }

        RssSource source = sourceOpt.get();
        long startTime = System.currentTimeMillis();
        RssFetchResultModel result = new RssFetchResultModel();

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(connectTimeout, TimeUnit.SECONDS)
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .followRedirects(true)
                .build();

        Request.Builder requestBuilder = new Request.Builder()
                .url(source.getFeedUrl())
                .header("User-Agent", "PersonalBlogRSS/1.0");

        // 增量抓取：添加条件请求头
        if (source.getEtag() != null && !source.getEtag().isEmpty()) {
            requestBuilder.header("If-None-Match", source.getEtag());
        }
        if (source.getLastModified() != null && !source.getLastModified().isEmpty()) {
            requestBuilder.header("If-Modified-Since", source.getLastModified());
        }

        try (Response response = client.newCall(requestBuilder.build()).execute()) {
            int statusCode = response.code();
            result.setHttpStatus(statusCode);

            if (statusCode == 304) {
                // 未修改
                source.setLastFetchTime(LocalDateTime.now());
                source.setLastFetchStatus(304);
                source.setHealthStatus("NORMAL");
                rssSourceRepository.save(source);
                result.setHealthStatus("NORMAL");
                result.setNewArticleCount(0);
                result.setSkippedCount(0);
                result.setDurationMs(System.currentTimeMillis() - startTime);
                log.info("RSS源 {} 未修改(304)，跳过", source.getName());
                return result;
            }

            if (statusCode != 200) {
                source.setLastFetchTime(LocalDateTime.now());
                source.setLastFetchStatus(statusCode);
                source.setHealthStatus(statusCode >= 400 ? "INVALID" : "TIMEOUT");
                source.setLastErrorMessage("HTTP " + statusCode);
                rssSourceRepository.save(source);
                result.setHealthStatus(source.getHealthStatus());
                result.setErrorMessage("HTTP " + statusCode);
                result.setDurationMs(System.currentTimeMillis() - startTime);
                return result;
            }

            // 保存条件响应头
            String etag = response.header("ETag");
            String lastModified = response.header("Last-Modified");
            if (etag != null) {
                source.setEtag(etag);
            }
            if (lastModified != null) {
                source.setLastModified(lastModified);
            }

            ResponseBody body = response.body();
            if (body == null) {
                source.setHealthStatus("INVALID");
                source.setLastErrorMessage("空响应体");
                rssSourceRepository.save(source);
                result.setHealthStatus("INVALID");
                result.setErrorMessage("空响应体");
                result.setDurationMs(System.currentTimeMillis() - startTime);
                return result;
            }

            // 使用Rome解析RSS/Atom
            int newCount = 0;
            int skippedCount = 0;
            try (InputStream is = body.byteStream();
                 XmlReader xmlReader = new XmlReader(is)) {

                SyndFeedInput input = new SyndFeedInput();
                SyndFeed feed = input.build(xmlReader);

                // 更新源名称（如果还是初始URL作为名称）
                if (source.getName().equals(source.getFeedUrl()) && feed.getTitle() != null) {
                    source.setName(feed.getTitle());
                }

                List<SyndEntry> entries = feed.getEntries();
                int processCount = Math.min(entries.size(), maxEntriesPerFeed);

                for (int i = 0; i < processCount; i++) {
                    SyndEntry entry = entries.get(i);
                    String guid = entry.getUri();
                    if (guid == null || guid.isEmpty()) {
                        guid = entry.getLink();
                    }
                    if (guid == null || guid.isEmpty()) {
                        continue;
                    }

                    // 去重检查
                    if (rssArticleRepository.findByGuid(guid).isPresent()) {
                        skippedCount++;
                        continue;
                    }

                    RssArticle article = new RssArticle();
                    article.setSourceId(source.getId());
                    article.setGuid(guid);
                    article.setTitle(entry.getTitle());
                    article.setLink(entry.getLink());
                    article.setAuthor(entry.getAuthor());

                    // 摘要
                    if (entry.getDescription() != null) {
                        article.setSummary(entry.getDescription().getValue());
                    }

                    // 完整内容
                    List<SyndContent> contents = entry.getContents();
                    if (contents != null && !contents.isEmpty()) {
                        StringBuilder contentBuilder = new StringBuilder();
                        for (SyndContent content : contents) {
                            contentBuilder.append(content.getValue());
                        }
                        article.setContent(contentBuilder.toString());
                    } else if (entry.getDescription() != null) {
                        article.setContent(entry.getDescription().getValue());
                    }

                    // 发布时间
                    Date publishedDate = entry.getPublishedDate();
                    if (publishedDate == null) {
                        publishedDate = entry.getUpdatedDate();
                    }
                    if (publishedDate != null) {
                        article.setPublishedAt(LocalDateTime.ofInstant(
                                publishedDate.toInstant(), ZoneId.of("GMT+8")));
                    }

                    // 缩略图
                    article.setThumbnailUrl(extractThumbnail(entry));

                    rssArticleRepository.save(article);
                    newCount++;
                }
            }

            source.setLastFetchTime(LocalDateTime.now());
            source.setLastFetchStatus(200);
            source.setHealthStatus("NORMAL");
            source.setLastErrorMessage(null);
            rssSourceRepository.save(source);

            result.setHttpStatus(200);
            result.setHealthStatus("NORMAL");
            result.setNewArticleCount(newCount);
            result.setSkippedCount(skippedCount);
            result.setDurationMs(System.currentTimeMillis() - startTime);

            log.info("RSS源 {} 抓取完成：新增{}篇，跳过{}篇，耗时{}ms",
                    source.getName(), newCount, skippedCount, result.getDurationMs());

        } catch (Exception e) {
            log.error("RSS源 {} 抓取失败: {}", source.getName(), e.getMessage(), e);
            source.setLastFetchTime(LocalDateTime.now());
            source.setHealthStatus("TIMEOUT");
            source.setLastErrorMessage(e.getMessage());
            rssSourceRepository.save(source);

            result.setHealthStatus("TIMEOUT");
            result.setErrorMessage(e.getMessage());
            result.setDurationMs(System.currentTimeMillis() - startTime);
        }

        return result;
    }

    @Override
    public String fetchRawXml(String feedUrl) {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(connectTimeout, TimeUnit.SECONDS)
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .followRedirects(true)
                .build();

        Request request = new Request.Builder()
                .url(feedUrl)
                .header("User-Agent", "PersonalBlogRSS/1.0")
                .build();

        try (Response response = client.newCall(request).execute()) {
            ResponseBody body = response.body();
            if (body != null) {
                return body.string();
            }
            return "";
        } catch (Exception e) {
            log.error("获取RSS原始XML失败: {}", e.getMessage());
            return "获取失败: " + e.getMessage();
        }
    }

    @Override
    public RssFeedMetaModel fetchFeedMeta(String feedUrl) {
        RssFeedMetaModel meta = new RssFeedMetaModel();

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(connectTimeout, TimeUnit.SECONDS)
                .readTimeout(readTimeout, TimeUnit.SECONDS)
                .followRedirects(true)
                .build();

        Request request = new Request.Builder()
                .url(feedUrl)
                .header("User-Agent", "PersonalBlogRSS/1.0")
                .build();

        try (Response response = client.newCall(request).execute()) {
            ResponseBody body = response.body();
            if (body == null) {
                return meta;
            }

            try (InputStream is = body.byteStream();
                 XmlReader xmlReader = new XmlReader(is)) {
                SyndFeedInput input = new SyndFeedInput();
                SyndFeed feed = input.build(xmlReader);

                meta.setFeedTitle(feed.getTitle());
                meta.setFeedLink(feed.getLink());
                meta.setFeedLanguage(feed.getLanguage());
                if (feed.getPublishedDate() != null) {
                    meta.setLastBuildDate(feed.getPublishedDate().toString());
                }
                meta.setEntryCount(feed.getEntries() != null ? feed.getEntries().size() : 0);
            }
        } catch (Exception e) {
            log.error("获取Feed元数据失败: {}", e.getMessage());
        }

        return meta;
    }

    /**
     * 从RSS条目中提取缩略图URL
     */
    private String extractThumbnail(SyndEntry entry) {
        // 优先从enclosure中查找图片
        List<SyndEnclosure> enclosures = entry.getEnclosures();
        if (enclosures != null) {
            for (SyndEnclosure enclosure : enclosures) {
                String type = enclosure.getType();
                if (type != null && type.startsWith("image/")) {
                    return enclosure.getUrl();
                }
            }
        }

        // 从content中提取第一个img标签
        String content = null;
        List<SyndContent> contents = entry.getContents();
        if (contents != null && !contents.isEmpty()) {
            content = contents.get(0).getValue();
        } else if (entry.getDescription() != null) {
            content = entry.getDescription().getValue();
        }

        if (content != null) {
            Matcher matcher = IMG_PATTERN.matcher(content);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }

        return null;
    }
}
