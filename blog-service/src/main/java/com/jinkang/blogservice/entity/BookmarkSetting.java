package com.jinkang.blogservice.entity;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 书签设置实体类
 * 用于存储书签功能的配置信息
 * author: Jinking
 */
@Data
@Entity(name = "bookmark_setting")
@Table(name = "bookmark_setting")
public class BookmarkSetting extends IDEntity {

    /**
     * 配置键名
     */
    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    /**
     * 配置值
     */
    @Column(name = "config_value", length = 500)
    private String configValue;

    /**
     * 配置描述
     */
    @Column(name = "description", length = 200)
    private String description;
}
