package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.SystemConfig;
import com.jinkang.blogservice.repository.SystemConfigRepository;
import com.jinkang.blogservice.service.SystemConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {

    private static final Logger log = LoggerFactory.getLogger(SystemConfigServiceImpl.class);

    @Resource
    private SystemConfigRepository systemConfigRepository;

    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigRepository.findAll();
    }

    @Override
    public List<SystemConfig> getConfigsByType(String configType) {
        return systemConfigRepository.findByConfigType(configType);
    }

    @Override
    public Optional<SystemConfig> getConfigByKey(String configKey) {
        return systemConfigRepository.findByConfigKey(configKey);
    }

    @Override
    public String getConfigValue(String configKey) {
        return systemConfigRepository.findByConfigKey(configKey)
                .map(SystemConfig::getConfigValue)
                .orElse(null);
    }

    @Override
    @Transactional
    public SystemConfig saveConfig(SystemConfig config) {
        return systemConfigRepository.save(config);
    }

    @Override
    @Transactional
    public SystemConfig updateConfig(String configKey, String configValue) {
        Optional<SystemConfig> optionalConfig = systemConfigRepository.findByConfigKey(configKey);
        if (optionalConfig.isPresent()) {
            SystemConfig config = optionalConfig.get();
            config.setConfigValue(configValue);
            return systemConfigRepository.save(config);
        } else {
            // 如果配置不存在，创建新配置
            log.warn("配置 {} 不存在，正在创建新配置", configKey);
            SystemConfig newConfig = new SystemConfig();
            newConfig.setConfigKey(configKey);
            newConfig.setConfigValue(configValue);
            // 从key中提取类型（如 ai.deepseek.enabled -> ai）
            String configType = configKey.split("\\.")[0];
            newConfig.setConfigType(configType);
            newConfig.setConfigName(configKey);
            newConfig.setDescription("自动创建的配置");
            newConfig.setEnabled(true);
            return systemConfigRepository.save(newConfig);
        }
    }

    @Override
    @Transactional
    public void deleteConfig(Integer configId) {
        systemConfigRepository.deleteById(configId);
    }

    @Override
    public boolean isConfigEnabled(String configKey) {
        return systemConfigRepository.findByConfigKey(configKey)
                .map(SystemConfig::getEnabled)
                .orElse(false);
    }

    @Override
    @PostConstruct
    @Transactional
    public void initializeDefaultConfigs() {
        if (systemConfigRepository.count() == 0) {
            log.info("初始化系统默认配置...");

            List<SystemConfig> defaultConfigs = Arrays.asList(
                    createConfig("sms.enabled", "false", "sms", "短信服务开关", "控制短信提醒功能是否启用", true),
                    createConfig("sms.provider", "aliyun", "sms", "短信服务商", "支持的运营商: aliyun, tencent, huaxin", true),
                    createConfig("sms.aliyun.accessKeyId", "", "sms", "阿里云AccessKeyId", "阿里云短信服务AccessKeyId", true),
                    createConfig("sms.aliyun.accessKeySecret", "", "sms", "阿里云AccessKeySecret", "阿里云短信服务AccessKeySecret", true),
                    createConfig("sms.aliyun.signName", "", "sms", "阿里云短信签名", "短信签名名称", true),
                    createConfig("sms.aliyun.templateCode", "", "sms", "阿里云短信模板码", "短信模板CODE", true),
                    createConfig("sms.tencent.appId", "", "sms", "腾讯云AppId", "腾讯云短信应用AppId", true),
                    createConfig("sms.tencent.appKey", "", "sms", "腾讯云AppKey", "腾讯云短信应用AppKey", true),
                    createConfig("sms.tencent.signName", "", "sms", "腾讯云签名", "短信签名内容", true),
                    createConfig("sms.tencent.templateId", "", "sms", "腾讯云模板ID", "短信模板ID", true),

                    createConfig("email.enabled", "false", "email", "邮件服务开关", "控制邮件提醒功能是否启用", true),
                    createConfig("email.smtp.host", "", "email", "SMTP服务器地址", "邮件SMTP服务器地址", true),
                    createConfig("email.smtp.port", "587", "email", "SMTP服务器端口", "邮件SMTP服务器端口", true),
                    createConfig("email.username", "", "email", "邮箱账号", "发送邮件的邮箱账号", true),
                    createConfig("email.password", "", "email", "邮箱密码", "发送邮件的邮箱密码或授权码", true),
                    createConfig("email.from", "", "email", "发件人地址", "默认发件人邮箱地址", true),

                    createConfig("wechat.enabled", "false", "wechat", "微信服务开关", "控制微信提醒功能是否启用", true),
                    createConfig("wechat.appId", "", "wechat", "微信AppId", "微信公众平台AppId", true),
                    createConfig("wechat.appSecret", "", "wechat", "微信AppSecret", "微信公众平台AppSecret", true),
                    createConfig("wechat.templateId", "", "wechat", "微信模板ID", "消息模板ID", true),
                    createConfig("wechat.miniProgramId", "", "wechat", "小程序ID", "微信小程序AppId（可选）", true),

                    createConfig("ai.deepseek.enabled", "false", "ai", "DeepSeek AI服务开关", "控制DeepSeek AI聊天功能是否启用", true),
                    createConfig("ai.deepseek.apiKey", "", "ai", "DeepSeek API Key", "DeepSeek平台API Key", true),
                    createConfig("ai.deepseek.baseUrl", "https://api.deepseek.com", "ai", "DeepSeek API地址", "DeepSeek API服务地址", true),
                    createConfig("ai.deepseek.model", "deepseek-chat", "ai", "DeepSeek模型", "使用的AI模型名称", true),
                    createConfig("ai.deepseek.temperature", "0.7", "ai", "温度参数", "生成文本的随机性（0-1之间）", true),
                    createConfig("ai.deepseek.maxTokens", "2048", "ai", "最大Token数", "单次回复最大Token数量", true),

                    createConfig("weather.seniverse.enabled", "true", "weather", "心知天气服务开关", "控制心知天气API是否启用", true),
                    createConfig("weather.seniverse.apiUrl", "https://api.seniverse.com", "weather", "心知天气API地址", "心知天气API服务地址", true),
                    createConfig("weather.seniverse.apiKey", "Swsf3zTzGJqk26hSc", "weather", "心知天气API Key", "心知天气API密钥", true)
            );

            systemConfigRepository.saveAll(defaultConfigs);
            log.info("系统默认配置初始化完成，共{}条配置", defaultConfigs.size());
        }
    }

    private SystemConfig createConfig(String key, String value, String type, String name, String desc, boolean enabled) {
        SystemConfig config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setConfigType(type);
        config.setConfigName(name);
        config.setDescription(desc);
        config.setEnabled(enabled);
        return config;
    }
}
