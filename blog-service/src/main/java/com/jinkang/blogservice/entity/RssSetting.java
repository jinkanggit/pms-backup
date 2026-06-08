package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;

/**
 * RSS全局设置实体
 */
@Data
@Entity(name = "rss_setting")
@EqualsAndHashCode(callSuper = true)
public class RssSetting extends IDEntity {

    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    @Column(name = "config_value", length = 500)
    private String configValue;

    @Column(name = "description", length = 200)
    private String description;
}
