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

                    createConfig("ai.deepseek.enabled", "false", "ai", "DeepSeek AI服务开关", "控制DeepSeek AI聊天功能是否启用", true),
                    createConfig("ai.deepseek.apiKey", "", "ai", "DeepSeek API Key", "DeepSeek平台API Key", true),
                    createConfig("ai.deepseek.baseUrl", "https://api.deepseek.com", "ai", "DeepSeek API地址", "DeepSeek API服务地址", true),
                    createConfig("ai.deepseek.model", "deepseek-chat", "ai", "DeepSeek模型", "使用的AI模型名称", true),
                    createConfig("ai.deepseek.temperature", "0.7", "ai", "温度参数", "生成文本的随机性（0-1之间）", true),
                    createConfig("ai.deepseek.maxTokens", "2048", "ai", "最大Token数", "单次回复最大Token数量", true),
                    createConfig("ai.deepseek.webSearchEnabled", "false", "ai", "联网搜索开关", "启用后AI聊天将先搜索互联网再回答问题", true),
                    createConfig("ai.deepseek.searchApiKey", "", "ai", "搜索API Key", "七牛云API Key，用于联网搜索（底层百度搜索），免费获取: https://s.qiniu.com/", true),
                    createConfig("ai.deepseek.searchBaseUrl", "https://api.qnaigc.com/v1", "ai", "搜索API地址", "七牛云百度搜索API地址，默认无需修改", true),

                    // 千问(Qwen)配置
                    createConfig("ai.qwen.enabled", "false", "ai", "千问AI服务开关", "控制千问AI聊天功能是否启用", true),
                    createConfig("ai.qwen.apiKey", "", "ai", "千问API Key", "阿里云百炼平台API Key，免费获取: https://bailian.console.aliyun.com/", true),
                    createConfig("ai.qwen.baseUrl", "https://dashscope.aliyuncs.com/compatible-mode/v1", "ai", "千问API地址", "千问API服务地址（兼容OpenAI格式），默认无需修改", true),
                    createConfig("ai.qwen.model", "qwen-plus", "ai", "千问模型", "使用的千问模型名称，如qwen-plus、qwen-turbo、qwen-max", true),
                    createConfig("ai.qwen.temperature", "0.7", "ai", "千问温度参数", "生成文本的随机性（0-1之间）", true),
                    createConfig("ai.qwen.maxTokens", "2048", "ai", "千问最大Token数", "单次回复最大Token数量", true),
                    createConfig("ai.qwen.webSearchEnabled", "false", "ai", "千问联网搜索开关", "启用后千问将原生联网搜索（enable_search），无需额外搜索API", true),

                    // 语音识别(ASR)配置 - 使用阿里云DashScope语音识别服务
                    createConfig("asr.enabled", "false", "asr", "语音识别服务开关", "启用后浏览器不支持Web Speech API时将使用阿里云语音识别（需配置API Key）", true),
                    createConfig("asr.apiKey", "", "asr", "语音识别API Key", "阿里云百炼平台API Key，与千问共用同一Key。未配置时自动使用千问API Key。获取: https://bailian.console.aliyun.com/", true),
                    createConfig("asr.baseUrl", "https://dashscope.aliyuncs.com/compatible-mode/v1", "asr", "语音识别API地址", "阿里云DashScope语音识别服务地址（兼容OpenAI格式），默认无需修改", true),
                    createConfig("asr.model", "paraformer-v2", "asr", "语音识别模型", "使用的语音识别模型，推荐paraformer-v2（中文最优），也可选paraformer-v1、sensevoice-v1", true),

                    createConfig("weather.seniverse.enabled", "true", "weather", "心知天气服务开关", "控制心知天气API是否启用", true),
                    createConfig("weather.seniverse.apiUrl", "https://api.seniverse.com", "weather", "心知天气API地址", "心知天气API服务地址", true),
                    createConfig("weather.seniverse.apiKey", "Swsf3zTzGJqk26hSc", "weather", "心知天气API Key", "心知天气API密钥", true),

                    createConfig("login.background.image", "", "login", "登录页背景图", "登录页左侧展示的背景图片URL，支持上传或输入外部URL", true),
                    createConfig("login.background.enabled", "true", "login", "启用自定义背景图", "启用后登录页将展示自定义背景图，否则使用默认图片", true),

                    // 七牛云OSS配置
                    createConfig("oss.qiniu.enabled", "false", "oss", "七牛云OSS开关", "启用后文件将上传到七牛云OSS，否则使用本地存储", true),
                    createConfig("oss.qiniu.accessKey", "", "oss", "AccessKey", "七牛云AccessKey，获取: https://portal.qiniu.com/user/key", true),
                    createConfig("oss.qiniu.secretKey", "", "oss", "SecretKey", "七牛云SecretKey，获取: https://portal.qiniu.com/user/key", true),
                    createConfig("oss.qiniu.bucket", "", "oss", "存储空间", "七牛云存储空间(Bucket)名称", true),
                    createConfig("oss.qiniu.domain", "", "oss", "CDN域名", "七牛云CDN加速域名，如 https://cdn.example.com", true),
                    createConfig("oss.qiniu.private", "true", "oss", "私有空间", "存储空间是否为私有（访问需要签名），公开空间请设为false", true),
                    createConfig("oss.qiniu.totalSpaceMB", "1024", "oss", "总空间容量(MB)", "七牛云存储空间总容量，用于首页显示，默认1024MB", true),
                    createConfig("oss.qiniu.backupEnabled", "false", "oss", "数据库备份到OSS", "启用后数据库备份文件将上传到七牛云OSS，否则备份到服务器本地", true)
            );

            systemConfigRepository.saveAll(defaultConfigs);
            log.info("系统默认配置初始化完成，共{}条配置", defaultConfigs.size());
        }
    }

    @Override
    @Transactional
    public void ensureLoginConfigsExist() {
        if (!systemConfigRepository.findByConfigKey("login.background.image").isPresent()) {
            systemConfigRepository.save(createConfig("login.background.image", "", "login", "登录页背景图", "登录页左侧展示的背景图片URL，支持上传或输入外部URL", true));
        }
        if (!systemConfigRepository.findByConfigKey("login.background.enabled").isPresent()) {
            systemConfigRepository.save(createConfig("login.background.enabled", "true", "login", "启用自定义背景图", "启用后登录页将展示自定义背景图，否则使用默认图片", true));
        }
    }

    @Override
    @Transactional
    public void ensureOssConfigsExist() {
        String[][] ossConfigs = {
                {"oss.qiniu.enabled", "false", "七牛云OSS开关", "启用后文件将上传到七牛云OSS，否则使用本地存储"},
                {"oss.qiniu.accessKey", "", "AccessKey", "七牛云AccessKey，获取: https://portal.qiniu.com/user/key"},
                {"oss.qiniu.secretKey", "", "SecretKey", "七牛云SecretKey，获取: https://portal.qiniu.com/user/key"},
                {"oss.qiniu.bucket", "", "存储空间", "七牛云存储空间(Bucket)名称"},
                {"oss.qiniu.domain", "", "CDN域名", "七牛云CDN加速域名，如 https://cdn.example.com"},
                {"oss.qiniu.totalSpaceMB", "1024", "总空间容量(MB)", "七牛云存储空间总容量，用于首页显示，默认1024MB"},
                {"oss.qiniu.backupEnabled", "false", "数据库备份到OSS", "启用后数据库备份文件将上传到七牛云OSS，否则备份到服务器本地"}
        };
        for (String[] cfg : ossConfigs) {
            if (!systemConfigRepository.findByConfigKey(cfg[0]).isPresent()) {
                systemConfigRepository.save(createConfig(cfg[0], cfg[1], "oss", cfg[2], cfg[3], true));
            }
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
