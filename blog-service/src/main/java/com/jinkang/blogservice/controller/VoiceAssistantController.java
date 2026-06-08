package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.service.VoiceAssistantService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Map;

@Api(tags = "语音助手管理")
@RestController
@RequestMapping("/api/voice")
public class VoiceAssistantController {

    private static final Logger log = LoggerFactory.getLogger(VoiceAssistantController.class);

    @Resource
    private VoiceAssistantService voiceAssistantService;

    @ApiOperation("解析语音文本，提取结构化信息")
    @PostMapping("/parse")
    public JsonResult<Map<String, Object>> parseVoiceText(@RequestBody ParseRequest request) {
        try {
            if (request.getText() == null || request.getText().trim().isEmpty()) {
                return JsonResult.error("文本内容不能为空");
            }
            log.info("收到语音文本解析请求，文本长度: {}", request.getText().length());
            Map<String, Object> result = voiceAssistantService.parseVoiceText(request.getText(), request.getProvider());
            return JsonResult.success(result);
        } catch (Exception e) {
            log.error("语音文本解析失败: {}", e.getMessage());
            return JsonResult.error("语音文本解析失败: " + e.getMessage());
        }
    }

    @ApiOperation("音频转写（降级方案）")
    @PostMapping("/transcribe")
    public JsonResult<String> transcribeAudio(@RequestParam("file") MultipartFile file,
                                               @RequestParam(value = "provider", defaultValue = "deepseek") String provider) {
        try {
            if (file.isEmpty()) {
                return JsonResult.error("音频文件不能为空");
            }
            if (file.getSize() > 5 * 1024 * 1024) {
                return JsonResult.error("音频文件大小不能超过5MB");
            }
            log.info("收到音频转写请求，文件大小: {} bytes", file.getSize());
            String originalFilename = file.getOriginalFilename();
            String format = "webm";
            if (originalFilename != null && originalFilename.contains(".")) {
                format = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
            }
            String text = voiceAssistantService.transcribeAudio(file.getBytes(), format);
            return JsonResult.success(text);
        } catch (Exception e) {
            log.error("音频转写失败: {}", e.getMessage());
            return JsonResult.error("音频转写失败: " + e.getMessage());
        }
    }

    @ApiOperation("检查语音功能支持状态")
    @GetMapping("/status")
    public JsonResult<Map<String, Object>> checkVoiceStatus() {
        try {
            Map<String, Object> status = new java.util.HashMap<>();
            status.put("aiEnabled", voiceAssistantService != null);
            status.put("asrConfigured", ((com.jinkang.blogservice.service.Impl.VoiceAssistantServiceImpl) voiceAssistantService).isAsrConfigured());
            // 读取Web Speech API开关配置
            String webSpeechApiValue = ((com.jinkang.blogservice.service.Impl.VoiceAssistantServiceImpl) voiceAssistantService).getSystemConfigValue("asr.webSpeechApi");
            status.put("webSpeechApi", "true".equals(webSpeechApiValue));
            return JsonResult.success(status);
        } catch (Exception e) {
            return JsonResult.error("检查语音状态失败: " + e.getMessage());
        }
    }

    public static class ParseRequest {
        private String text;
        private String provider;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }
    }
}
