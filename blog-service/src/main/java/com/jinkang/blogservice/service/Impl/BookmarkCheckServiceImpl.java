package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.Bookmark;
import com.jinkang.blogservice.entity.BookmarkSetting;
import com.jinkang.blogservice.model.ProgressInfo;
import com.jinkang.blogservice.repository.BookmarkRepository;
import com.jinkang.blogservice.repository.BookmarkSettingRepository;
import com.jinkang.blogservice.service.BookmarkCheckService;
import com.jinkang.blogservice.service.TaskExecutionLogService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class BookmarkCheckServiceImpl implements BookmarkCheckService {

    private static final int DEFAULT_CHECK_INTERVAL_HOURS = 24;
    private static final int BATCH_SIZE = 100;
    private static final int MAX_CONCURRENT = 20;
    private static final int CHECK_TIMEOUT_SECONDS = 5;

    @Resource
    private BookmarkRepository bookmarkRepository;

    @Resource
    private BookmarkSettingRepository bookmarkSettingRepository;

    @Resource
    private OkHttpClient okHttpClient;

    @Resource
    private TaskExecutionLogService taskExecutionLogService;

    private OkHttpClient timeoutClient;

    private final ExecutorService executorService = new ThreadPoolExecutor(
            MAX_CONCURRENT,
            MAX_CONCURRENT,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(500),
            new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "bookmark-check-" + threadNumber.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    @javax.annotation.PostConstruct
    public void init() {
        this.timeoutClient = okHttpClient.newBuilder()
                .connectTimeout(CHECK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(CHECK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();
    }

    private volatile ProgressInfo checkProgress = ProgressInfo.idle();
    private final AtomicInteger checkCurrentIndex = new AtomicInteger(0);
    private final AtomicInteger checkTotalCount = new AtomicInteger(0);

    @Override
    @Scheduled(cron = "0 0 */1 * * ?")
    public void checkAllBookmarks() {
        runCheckAllBookmarks();
    }

    private void runCheckAllBookmarks() {
        long startTime = System.currentTimeMillis();
        int intervalHours = getCheckIntervalHours();
        LocalDateTime threshold = LocalDateTime.now().minusHours(intervalHours);

        log.info("开始批量检测书签可用性，检测间隔: {} 小时", intervalHours);

        Pageable pageable = PageRequest.of(0, BATCH_SIZE);
        List<Bookmark> bookmarksToCheck;

        AtomicInteger totalChecked = new AtomicInteger(0);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        AtomicInteger totalCount = new AtomicInteger(0);

        try {
            List<Bookmark> allBookmarks = new ArrayList<>();
            do {
                bookmarksToCheck = bookmarkRepository.findNeedCheck(threshold, pageable);
                if (bookmarksToCheck.isEmpty()) {
                    break;
                }
                allBookmarks.addAll(bookmarksToCheck);
                pageable = PageRequest.of(pageable.getPageNumber() + 1, BATCH_SIZE);
            } while (!bookmarksToCheck.isEmpty());

            totalCount.set(allBookmarks.size());
            checkTotalCount.set(totalCount.get());
            checkCurrentIndex.set(0);
            checkProgress = ProgressInfo.running(0, totalCount.get());

            List<CompletableFuture<Void>> futures = new ArrayList<>();
            for (Bookmark bookmark : allBookmarks) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        checkSingleBookmark(bookmark);
                        int checked = totalChecked.incrementAndGet();
                        int current = checkCurrentIndex.incrementAndGet();
                        checkProgress = ProgressInfo.running(current, checkTotalCount.get());
                        if (Boolean.TRUE.equals(bookmark.getIsActive())) {
                            successCount.incrementAndGet();
                        } else {
                            failCount.incrementAndGet();
                        }
                    } catch (Exception e) {
                        log.error("检测书签失败 ID: {}, 错误: {}", bookmark.getId(), e.getMessage());
                        int checked = totalChecked.incrementAndGet();
                        int current = checkCurrentIndex.incrementAndGet();
                        checkProgress = ProgressInfo.running(current, checkTotalCount.get());
                        failCount.incrementAndGet();
                    }
                }, executorService);
                futures.add(future);
            }

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            checkProgress = ProgressInfo.completed(totalCount.get());

            log.info("批量检测完成，共检测 {} 个书签，成功: {}, 失败: {}",
                    totalChecked.get(), successCount.get(), failCount.get());

            if (totalChecked.get() > 0) {
                long duration = System.currentTimeMillis() - startTime;
                taskExecutionLogService.logTaskExecution("书签检测", "书签可用性检测", duration, "SUCCESS",
                        "检测" + totalChecked.get() + "个书签，" + successCount.get() + "个可用，" + failCount.get() + "个不可用", null);
            }
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            taskExecutionLogService.logTaskExecution("书签检测", "书签可用性检测", duration, "FAILED", null, e.getMessage());
        }
    }

    @Override
    public void checkBookmarkById(Integer id) {
        Bookmark bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("书签不存在"));
        checkSingleBookmark(bookmark);
    }

    @Override
    public int getCheckIntervalHours() {
        Optional<BookmarkSetting> setting = bookmarkSettingRepository.findByConfigKey("bookmark.check_interval_hours");
        if (setting.isPresent()) {
            try {
                return Integer.parseInt(setting.get().getConfigValue());
            } catch (NumberFormatException e) {
                return DEFAULT_CHECK_INTERVAL_HOURS;
            }
        }
        return DEFAULT_CHECK_INTERVAL_HOURS;
    }

    @Override
    @Async
    public void batchCheckAllBookmarks() {
        log.info("开始手动批量检测所有书签");
        checkAllBookmarks();
    }

    private void checkSingleBookmark(Bookmark bookmark) {
        Request request = new Request.Builder()
                .url(bookmark.getUrl())
                .head()
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .build();

        try (Response response = timeoutClient.newCall(request).execute()) {
            int responseCode = response.code();
            bookmark.setHttpStatus(responseCode);
            bookmark.setIsActive(responseCode >= 200 && responseCode < 400);
            bookmark.setLastCheckedAt(LocalDateTime.now());
            bookmark.setCheckError(null);
        } catch (IOException e) {
            bookmark.setIsActive(false);
            bookmark.setLastCheckedAt(LocalDateTime.now());
            bookmark.setCheckError(e.getMessage());
            log.debug("书签检测失败 ID: {}, URL: {}, 错误: {}", bookmark.getId(), bookmark.getUrl(), e.getMessage());
        }
        
        bookmarkRepository.save(bookmark);
    }

    @Override
    public ProgressInfo getCheckProgress() {
        return checkProgress;
    }
}
