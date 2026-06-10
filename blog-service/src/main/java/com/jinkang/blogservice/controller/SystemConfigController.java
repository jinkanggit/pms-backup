package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.entity.SystemConfig;
import com.jinkang.blogservice.service.EmailService;
import com.jinkang.blogservice.service.QiniuOssService;
import com.jinkang.blogservice.service.SystemConfigService;
import com.jinkang.blogservice.util.FileUtils;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "系统配置管理")
@RestController
@RequestMapping("/api/system/config")
public class SystemConfigController {

    private static final Logger log = LoggerFactory.getLogger(SystemConfigController.class);

    @Value("${upload.local.path:/tmp/personal-blog/uploadFile/}")
    private String uploadLocalPath;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private EmailService emailService;

    @Resource
    private QiniuOssService qiniuOssService;

    @ApiOperation("获取所有配置")
    @GetMapping("/list")
    public JsonResult<List<SystemConfig>> getAllConfigs() {
        List<SystemConfig> configs = systemConfigService.getAllConfigs();
        // 给七牛云图片URL补签名 + 敏感字段脱敏
        configs.forEach(c -> {
            if (c.getConfigValue() != null && c.getConfigValue().contains("qiniu")) {
                c.setConfigValue(qiniuOssService.signUrl(c.getConfigValue()));
            }
            // 敏感字段脱敏
            if (isSensitiveKey(c.getConfigKey()) && c.getConfigValue() != null && !c.getConfigValue().isEmpty()) {
                c.setConfigValue(maskSensitiveValue(c.getConfigValue()));
            }
        });
        return JsonResult.success(configs);
    }

    @ApiOperation("根据类型获取配置")
    @GetMapping("/type/{configType}")
    public JsonResult<List<SystemConfig>> getConfigsByType(@PathVariable String configType) {
        List<SystemConfig> configs = systemConfigService.getConfigsByType(configType);
        // 敏感字段脱敏
        configs.forEach(c -> {
            if (isSensitiveKey(c.getConfigKey()) && c.getConfigValue() != null && !c.getConfigValue().isEmpty()) {
                c.setConfigValue(maskSensitiveValue(c.getConfigValue()));
            }
        });
        return JsonResult.success(configs);
    }

    @ApiOperation("获取单个配置")
    @GetMapping("/{configKey}")
    public JsonResult<SystemConfig> getConfig(@PathVariable String configKey) {
        return systemConfigService.getConfigByKey(configKey)
                .map(JsonResult::success)
                .orElse(JsonResult.error("配置不存在"));
    }

    @ApiOperation("获取配置值")
    @GetMapping("/value/{configKey}")
    public JsonResult<String> getConfigValue(@PathVariable String configKey) {
        // 敏感配置不返回原始值，防止API密钥等泄露
        if (isSensitiveKey(configKey)) {
            String value = systemConfigService.getConfigValue(configKey);
            return JsonResult.success(value != null && !value.isEmpty() ? maskSensitiveValue(value) : value);
        }
        String value = systemConfigService.getConfigValue(configKey);
        return JsonResult.success(value);
    }

    @ApiOperation("获取短信配置")
    @GetMapping("/sms")
    public JsonResult<List<SystemConfig>> getSmsConfigs() {
        return JsonResult.success(systemConfigService.getConfigsByType("sms"));
    }

    @ApiOperation("获取邮件配置")
    @GetMapping("/email")
    public JsonResult<List<SystemConfig>> getEmailConfigs() {
        return JsonResult.success(systemConfigService.getConfigsByType("email"));
    }

    @ApiOperation("获取AI配置")
    @GetMapping("/ai")
    public JsonResult<List<SystemConfig>> getAiConfigs() {
        return JsonResult.success(systemConfigService.getConfigsByType("ai"));
    }

    @ApiOperation("保存配置")
    @PostMapping
    public JsonResult<SystemConfig> saveConfig(@RequestBody SystemConfig config) {
        log.info("保存配置: key={}, value={}", config.getConfigKey(), config.getConfigValue());
        SystemConfig saved = systemConfigService.saveConfig(config);
        return JsonResult.success(saved);
    }

    @ApiOperation("更新配置")
    @PutMapping("/{configKey}")
    public JsonResult<SystemConfig> updateConfig(@PathVariable String configKey, @RequestBody Map<String, String> params) {
        String configValue = params.get("configValue");
        // 脱敏标记值不更新（前端未修改敏感字段时传回脱敏值）
        if (configValue != null && configValue.contains("***")) {
            SystemConfig existing = systemConfigService.getConfigByKey(configKey).orElse(null);
            if (existing != null) {
                return JsonResult.success(existing);
            }
            return JsonResult.error("配置不存在");
        }
        log.info("更新配置: key={}", configKey);
        SystemConfig updated = systemConfigService.updateConfig(configKey, configValue);
        if (updated != null) {
            return JsonResult.success(updated);
        }
        return JsonResult.error("配置不存在");
    }

    @ApiOperation("批量更新配置")
    @PutMapping("/batch")
    public JsonResult<String> batchUpdateConfigs(@RequestBody List<Map<String, String>> configs) {
        log.info("批量更新配置，数量: {}", configs.size());
        for (Map<String, String> config : configs) {
            String key = config.get("configKey");
            String value = config.get("configValue");
            // 跳过脱敏标记值（前端未修改敏感字段时传回脱敏值）
            if (value != null && value.contains("***")) {
                continue;
            }
            systemConfigService.updateConfig(key, value);
        }
        return JsonResult.success("批量更新成功");
    }

    @ApiOperation("删除配置")
    @DeleteMapping("/{configId}")
    public JsonResult<String> deleteConfig(@PathVariable Integer configId) {
        log.info("删除配置: id={}", configId);
        systemConfigService.deleteConfig(configId);
        return JsonResult.success("删除成功");
    }

    @ApiOperation("检查配置是否启用")
    @GetMapping("/enabled/{configKey}")
    public JsonResult<Boolean> isConfigEnabled(@PathVariable String configKey) {
        return JsonResult.success(systemConfigService.isConfigEnabled(configKey));
    }

    @ApiOperation("重新初始化默认配置")
    @PostMapping("/init")
    public JsonResult<String> initDefaultConfigs() {
        log.info("手动触发默认配置初始化");
        systemConfigService.initializeDefaultConfigs();
        systemConfigService.ensureLoginConfigsExist();
        systemConfigService.ensureOssConfigsExist();
        return JsonResult.success("初始化完成");
    }

    @ApiOperation("上传登录页背景图")
    @PostMapping("/login/upload-background")
    public JsonResult<Map<String, String>> uploadLoginBackground(@RequestParam("file") MultipartFile file) {
        try {
            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return JsonResult.error("只能上传图片文件");
            }

            // Validate file size (max 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return JsonResult.error("图片大小不能超过5MB");
            }

            String fileUrl;

            if (qiniuOssService.isEnabled()) {
                fileUrl = qiniuOssService.upload(file, "login/");
            } else {
                // Generate file name using MD5
                String originalFilename = file.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
                String fileMd5 = FileUtils.getMd5(file.getInputStream());
                String newFileName = fileMd5 + extension;

                // Save to configured upload directory
                String uploadDir = uploadLocalPath + "login/";
                java.io.File dir = new java.io.File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                java.io.File dest = new java.io.File(dir, newFileName);
                file.transferTo(dest.getAbsoluteFile());

                // Build URL - 使用与文章上传一致的URL路径
                fileUrl = "/blog/uploadFile/login/" + newFileName;
            }

            // Ensure login configs exist, then update
            systemConfigService.ensureLoginConfigsExist();
            systemConfigService.updateConfig("login.background.image", fileUrl);

            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            return JsonResult.success(result);
        } catch (Exception e) {
            log.error("上传登录页背景图失败", e);
            return JsonResult.error("上传失败: " + e.getMessage());
        }
    }

    @ApiOperation("测试邮件发送")
    @PostMapping("/email/test")
    public JsonResult<String> testEmailSend(@RequestBody Map<String, String> params) {
        String to = params.get("to");
        if (to == null || to.isEmpty()) {
            return JsonResult.error("收件人邮箱不能为空");
        }
        
        log.info("测试邮件发送到: {}", to);
        
        try {
            String subject = "系统配置测试邮件";
            String content = "这是一封测试邮件，如果您收到此邮件，说明邮件配置正确。\n\n发送时间: " + new java.util.Date();
            emailService.sendSimpleEmail(to, subject, content);
            return JsonResult.success("邮件发送成功，请检查收件箱");
        } catch (Exception e) {
            log.error("邮件发送失败", e);
            return JsonResult.error("邮件发送失败: " + e.getMessage());
        }
    }

    @ApiOperation("获取OSS存储容量")
    @GetMapping("/oss/usage")
    public JsonResult<Map<String, Object>> getOssUsage() {
        Map<String, Object> usage = new HashMap<>();
        usage.put("enabled", qiniuOssService.isEnabled());
        usage.put("usedMB", qiniuOssService.getUsedSpaceMB());
        usage.put("totalMB", qiniuOssService.getTotalSpaceMB());
        return JsonResult.success(usage);
    }

    /**
     * 判断配置key是否为敏感字段
     */
    private boolean isSensitiveKey(String key) {
        if (key == null) return false;
        String lowerKey = key.toLowerCase();
        return lowerKey.contains("apikey") || lowerKey.contains("api_key")
                || lowerKey.contains("secretkey") || lowerKey.contains("secret_key")
                || lowerKey.contains("accesskey") || lowerKey.contains("access_key")
                || lowerKey.contains("password") || lowerKey.contains("passwd");
    }

    /**
     * 对敏感值进行脱敏，保留前4位和后4位
     */
    private String maskSensitiveValue(String value) {
        if (value == null || value.length() <= 8) {
            return "****";
        }
        return value.substring(0, 4) + "***" + value.substring(value.length() - 4);
    }
}
