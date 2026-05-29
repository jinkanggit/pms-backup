package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.Bookmark;
import com.jinkang.blogservice.model.ProgressInfo;

import java.util.List;
import java.util.Map;

public interface AiAnalysisService {

    void analyzeBookmarksAsync(List<Bookmark> bookmarks);

    void analyzeSingleBookmark(Bookmark bookmark);

    void clearCache();

    int getCacheSize();

    Map<String, Object> getCacheInfo();

    ProgressInfo getAiProgress();
}
