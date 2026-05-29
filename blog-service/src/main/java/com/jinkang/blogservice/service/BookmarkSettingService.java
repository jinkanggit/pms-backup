package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.BookmarkSettingModel;

import java.util.List;

public interface BookmarkSettingService {

    List<BookmarkSettingModel> getAllSettings();

    BookmarkSettingModel getSettingByKey(String key);

    void saveSetting(String key, String value, String description);

    void saveSettings(List<BookmarkSettingModel> settings);
}
