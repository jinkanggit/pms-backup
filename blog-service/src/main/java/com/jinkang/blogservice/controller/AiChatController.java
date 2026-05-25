package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.model.ChatMessage;
import com.jinkang.blogservice.service.DeepSeekService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Api(tags = "AI聊天管理")
@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    private static final Logger log = LoggerFactory.getLogger(AiChatController.class);

    @Resource
    private DeepSeekService deepSeekService;

    @ApiOperation("检查AI服务状态")
    @GetMapping("/status")
    public JsonResult<Boolean> checkStatus() {
        try {
            boolean enabled = deepSeekService.isEnabled();
            return JsonResult.success(enabled);
        } catch (Exception e) {
            log.error("检查AI服务状态失败: {}", e.getMessage());
            return JsonResult.error("检查AI服务状态失败: " + e.getMessage());
        }
    }

    @ApiOperation("发送消息并获取AI回复")
    @PostMapping("/chat")
    public JsonResult<String> chat(@RequestBody ChatRequest request) {
        try {
            log.info("收到AI聊天请求，消息数: {}", request.getMessages() != null ? request.getMessages().size() : 0);
            
            if (request.getMessages() == null || request.getMessages().isEmpty()) {
                return JsonResult.error("消息列表不能为空");
            }

            List<ChatMessage> messages = new ArrayList<>();
            for (ChatRequest.Message msg : request.getMessages()) {
                ChatMessage chatMessage = new ChatMessage(msg.getRole(), msg.getContent());
                messages.add(chatMessage);
            }

            String reply = deepSeekService.chat(messages);
            return JsonResult.success(reply);
        } catch (Exception e) {
            log.error("AI聊天请求失败: {}", e.getMessage());
            return JsonResult.error(e.getMessage());
        }
    }

    @ApiOperation("获取AI配置信息")
    @GetMapping("/config")
    public JsonResult<AiConfig> getConfig() {
        try {
            AiConfig config = new AiConfig();
            config.setEnabled(deepSeekService.isEnabled());
            config.setModel(deepSeekService.getModel());
            config.setBaseUrl(deepSeekService.getBaseUrl());
            config.setTemperature(deepSeekService.getTemperature());
            config.setMaxTokens(deepSeekService.getMaxTokens());
            return JsonResult.success(config);
        } catch (Exception e) {
            log.error("获取AI配置失败: {}", e.getMessage());
            return JsonResult.error("获取AI配置失败: " + e.getMessage());
        }
    }

    public static class ChatRequest {
        private List<Message> messages;

        public List<Message> getMessages() {
            return messages;
        }

        public void setMessages(List<Message> messages) {
            this.messages = messages;
        }

        public static class Message {
            private String role;
            private String content;

            public String getRole() {
                return role;
            }

            public void setRole(String role) {
                this.role = role;
            }

            public String getContent() {
                return content;
            }

            public void setContent(String content) {
                this.content = content;
            }
        }
    }

    public static class AiConfig {
        private boolean enabled;
        private String model;
        private String baseUrl;
        private Double temperature;
        private Integer maxTokens;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public Double getTemperature() {
            return temperature;
        }

        public void setTemperature(Double temperature) {
            this.temperature = temperature;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }
    }
}
