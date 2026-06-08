package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.SystemConfig;

import java.util.List;
import java.util.Optional;

public interface SystemConfigService {

    List<SystemConfig> getAllConfigs();

    List<SystemConfig> getConfigsByType(String configType);

    Optional<SystemConfig> getConfigByKey(String configKey);

    String getConfigValue(String configKey);

    SystemConfig saveConfig(SystemConfig config);

    SystemConfig updateConfig(String configKey, String configValue);

    void deleteConfig(Integer configId);

    boolean isConfigEnabled(String configKey);

    void initializeDefaultConfigs();

    void ensureLoginConfigsExist();

    void ensureOssConfigsExist();
}
