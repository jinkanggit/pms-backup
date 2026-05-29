package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.ProgressInfo;

public interface BookmarkCheckService {

    void checkAllBookmarks();

    void checkBookmarkById(Integer id);

    int getCheckIntervalHours();

    void batchCheckAllBookmarks();

    ProgressInfo getCheckProgress();
}
