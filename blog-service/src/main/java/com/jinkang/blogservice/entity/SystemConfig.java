package com.jinkang.blogservice.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

/**
 * 系统配置实体类
 * 用于存储系统级别的配置信息
 * author: Jinking
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Entity(name = "system_config")
public class SystemConfig extends AuditingEntity {

    /**
     * 配置ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "config_id")
    private Integer configId;

    /**
     * 配置键名（唯一）
     */
    @Column(name = "config_key", unique = true, nullable = false)
    private String configKey;

    /**
     * 配置值
     */
    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;

    /**
     * 配置类型（如：string、int、boolean、json）
     */
    @Column(name = "config_type")
    private String configType;

    /**
     * 配置显示名称
     */
    @Column(name = "config_name")
    private String configName;

    /**
     * 配置描述说明
     */
    @Column(name = "description")
    private String description;

    /**
     * 是否启用
     */
    @Column(name = "enabled")
    private Boolean enabled;
}
