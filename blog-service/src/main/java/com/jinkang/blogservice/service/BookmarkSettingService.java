package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.BookmarkSettingModel;

import java.util.List;

/**
 * 书签设置服务接口
 * 提供书签相关配置的管理操作
 * author: Jinking
 */
public interface BookmarkSettingService {

    /**
     * 获取所有设置
     *
     * @return 设置列表
     */
    List<BookmarkSettingModel> getAllSettings();

    /**
     * 根据键名获取设置
     *
     * @param key 配置键名
     * @return 设置模型
     */
    BookmarkSettingModel getSettingByKey(String key);

    /**
     * 保存单个设置
     *
     * @param key         配置键名
     * @param value       配置值
     * @param description 配置描述
     */
    void saveSetting(String key, String value, String description);

    /**
     * 批量保存设置
     *
     * @param settings 设置列表
     */
    void saveSettings(List<BookmarkSettingModel> settings);
}
