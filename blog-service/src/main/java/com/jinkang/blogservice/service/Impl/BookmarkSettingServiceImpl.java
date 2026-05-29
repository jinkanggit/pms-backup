package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.BookmarkSetting;
import com.jinkang.blogservice.model.BookmarkSettingModel;
import com.jinkang.blogservice.repository.BookmarkSettingRepository;
import com.jinkang.blogservice.service.BookmarkSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BookmarkSettingServiceImpl implements BookmarkSettingService {

    @Resource
    private BookmarkSettingRepository bookmarkSettingRepository;

    @PostConstruct
    public void initDefaultSettings() {
        initSettingIfAbsent("bookmark.check_interval_hours", "24", "可用性检测时间间隔（小时）");
        initSettingIfAbsent("bookmark.ai_enabled", "true", "是否启用AI分析");
        initSettingIfAbsent("bookmark.ai_batch_size", "10", "AI分析每批次数量");
    }

    private void initSettingIfAbsent(String key, String defaultValue, String description) {
        Optional<BookmarkSetting> existing = bookmarkSettingRepository.findByConfigKey(key);
        if (!existing.isPresent()) {
            BookmarkSetting setting = new BookmarkSetting();
            setting.setConfigKey(key);
            setting.setConfigValue(defaultValue);
            setting.setDescription(description);
            bookmarkSettingRepository.save(setting);
            log.info("初始化书签设置: {} = {}", key, defaultValue);
        }
    }

    @Override
    public List<BookmarkSettingModel> getAllSettings() {
        return bookmarkSettingRepository.findAll().stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());
    }

    @Override
    public BookmarkSettingModel getSettingByKey(String key) {
        return bookmarkSettingRepository.findByConfigKey(key)
                .map(this::convertToModel)
                .orElse(null);
    }

    @Override
    @Transactional
    public void saveSetting(String key, String value, String description) {
        Optional<BookmarkSetting> existing = bookmarkSettingRepository.findByConfigKey(key);
        BookmarkSetting setting;
        if (existing.isPresent()) {
            setting = existing.get();
            setting.setConfigValue(value);
            if (description != null) {
                setting.setDescription(description);
            }
        } else {
            setting = new BookmarkSetting();
            setting.setConfigKey(key);
            setting.setConfigValue(value);
            setting.setDescription(description);
        }
        bookmarkSettingRepository.save(setting);
    }

    @Override
    @Transactional
    public void saveSettings(List<BookmarkSettingModel> settings) {
        for (BookmarkSettingModel model : settings) {
            saveSetting(model.getConfigKey(), model.getConfigValue(), model.getDescription());
        }
    }

    private BookmarkSettingModel convertToModel(BookmarkSetting entity) {
        BookmarkSettingModel model = new BookmarkSettingModel();
        BeanUtils.copyProperties(entity, model);
        return model;
    }
}
