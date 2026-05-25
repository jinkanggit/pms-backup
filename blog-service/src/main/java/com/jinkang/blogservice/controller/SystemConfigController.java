package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.entity.SystemConfig;
import com.jinkang.blogservice.service.EmailService;
import com.jinkang.blogservice.service.SystemConfigService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Api(tags = "系统配置管理")
@RestController
@RequestMapping("/api/system/config")
public class SystemConfigController {

    private static final Logger log = LoggerFactory.getLogger(SystemConfigController.class);

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private EmailService emailService;

    @ApiOperation("获取所有配置")
    @GetMapping("/list")
    public JsonResult<List<SystemConfig>> getAllConfigs() {
        return JsonResult.success(systemConfigService.getAllConfigs());
    }

    @ApiOperation("根据类型获取配置")
    @GetMapping("/type/{configType}")
    public JsonResult<List<SystemConfig>> getConfigsByType(@PathVariable String configType) {
        return JsonResult.success(systemConfigService.getConfigsByType(configType));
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

    @ApiOperation("获取微信配置")
    @GetMapping("/wechat")
    public JsonResult<List<SystemConfig>> getWechatConfigs() {
        return JsonResult.success(systemConfigService.getConfigsByType("wechat"));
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
        log.info("更新配置: key={}, value={}", configKey, configValue);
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
        return JsonResult.success("初始化完成");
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
}
