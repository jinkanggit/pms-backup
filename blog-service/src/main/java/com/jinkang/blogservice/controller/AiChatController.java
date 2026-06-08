package com.jinkang.blogservice.controller;

import com.jinkang.blogservice.entity.AiChatMessage;
import com.jinkang.blogservice.entity.AiChatSession;
import com.jinkang.blogservice.entity.AiSystemPromptTemplate;
import com.jinkang.blogservice.model.ChatMessage;
import com.jinkang.blogservice.service.AiChatService;
import com.jinkang.blogservice.service.DeepSeekService;
import com.jinkang.blogservice.util.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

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

    @Resource
    private AiChatService aiChatService;

    @Resource
    private com.jinkang.blogservice.service.SystemConfigService systemConfigService;

    @ApiOperation("检查AI服务状态")
    @GetMapping("/status")
    public JsonResult<Boolean> checkStatus() {
        try {
            // 任一AI服务启用即返回true
            boolean enabled = deepSeekService.isEnabled() || deepSeekService.isQwenEnabled();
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
            log.info("收到AI聊天请求，消息数: {}, 联网搜索: {}, 提供商: {}", 
                    request.getMessages() != null ? request.getMessages().size() : 0,
                    request.isWebSearch(),
                    request.getProvider());
            
            if (request.getMessages() == null || request.getMessages().isEmpty()) {
                return JsonResult.error("消息列表不能为空");
            }

            List<ChatMessage> messages = new ArrayList<>();
            for (ChatRequest.Message msg : request.getMessages()) {
                ChatMessage chatMessage = new ChatMessage(msg.getRole(), msg.getContent());
                messages.add(chatMessage);
            }

            // 根据provider选择不同的AI服务
            String provider = request.getProvider();
            String reply;
            if ("qwen".equals(provider)) {
                reply = deepSeekService.qwenChat(messages, request.isWebSearch());
            } else {
                reply = deepSeekService.chat(messages, request.isWebSearch());
            }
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
            config.setWebSearchEnabled(deepSeekService.isWebSearchEnabled());
            config.setQwenEnabled(deepSeekService.isQwenEnabled());
            config.setQwenModel(systemConfigService.getConfigValue("ai.qwen.model"));
            config.setQwenBaseUrl(systemConfigService.getConfigValue("ai.qwen.baseUrl"));
            config.setQwenWebSearchEnabled(deepSeekService.isQwenEnabled() && 
                    "true".equals(systemConfigService.getConfigValue("ai.qwen.webSearchEnabled")));
            return JsonResult.success(config);
        } catch (Exception e) {
            log.error("获取AI配置失败: {}", e.getMessage());
            return JsonResult.error("获取AI配置失败: " + e.getMessage());
        }
    }

    public static class ChatRequest {
        private List<Message> messages;
        private boolean webSearch;
        private String provider; // "deepseek" 或 "qwen"，默认 "deepseek"

        public List<Message> getMessages() {
            return messages;
        }

        public void setMessages(List<Message> messages) {
            this.messages = messages;
        }

        public boolean isWebSearch() {
            return webSearch;
        }

        public void setWebSearch(boolean webSearch) {
            this.webSearch = webSearch;
        }

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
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
        // DeepSeek配置
        private boolean enabled;
        private String model;
        private String baseUrl;
        private Double temperature;
        private Integer maxTokens;
        private boolean webSearchEnabled;

        // 千问配置
        private boolean qwenEnabled;
        private String qwenModel;
        private String qwenBaseUrl;
        private boolean qwenWebSearchEnabled;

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

        public boolean isWebSearchEnabled() {
            return webSearchEnabled;
        }

        public void setWebSearchEnabled(boolean webSearchEnabled) {
            this.webSearchEnabled = webSearchEnabled;
        }

        public boolean isQwenEnabled() {
            return qwenEnabled;
        }

        public void setQwenEnabled(boolean qwenEnabled) {
            this.qwenEnabled = qwenEnabled;
        }

        public String getQwenModel() {
            return qwenModel;
        }

        public void setQwenModel(String qwenModel) {
            this.qwenModel = qwenModel;
        }

        public String getQwenBaseUrl() {
            return qwenBaseUrl;
        }

        public void setQwenBaseUrl(String qwenBaseUrl) {
            this.qwenBaseUrl = qwenBaseUrl;
        }

        public boolean isQwenWebSearchEnabled() {
            return qwenWebSearchEnabled;
        }

        public void setQwenWebSearchEnabled(boolean qwenWebSearchEnabled) {
            this.qwenWebSearchEnabled = qwenWebSearchEnabled;
        }
    }

    // ========== 流式输出相关接口 ==========

    @ApiOperation("发送消息并获取流式AI回复")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public void streamChat(@RequestBody ChatRequest request, javax.servlet.http.HttpServletResponse response) {
        log.info("收到AI流式聊天请求，消息数: {}, 联网搜索: {}, 提供商: {}",
                request.getMessages() != null ? request.getMessages().size() : 0,
                request.isWebSearch(),
                request.getProvider());

        List<ChatMessage> messages = new ArrayList<>();
        if (request.getMessages() != null) {
            for (ChatRequest.Message msg : request.getMessages()) {
                ChatMessage chatMessage = new ChatMessage(msg.getRole(), msg.getContent());
                messages.add(chatMessage);
            }
        }

        deepSeekService.streamChatDirect(messages, request.isWebSearch(), request.getProvider(), response);
    }

    // ========== 会话管理相关接口 ==========

    @ApiOperation("获取所有会话列表")
    @GetMapping("/sessions")
    public JsonResult<List<AiChatSession>> getSessions() {
        try {
            return JsonResult.success(aiChatService.getAllSessions());
        } catch (Exception e) {
            log.error("获取会话列表失败", e);
            return JsonResult.error("获取会话列表失败");
        }
    }

    @ApiOperation("创建新会话")
    @PostMapping("/sessions")
    public JsonResult<AiChatSession> createSession(@RequestBody CreateSessionRequest request) {
        try {
            AiChatSession session = aiChatService.createSession(
                    request.getTitle(),
                    request.getSystemPrompt(),
                    request.getProvider()
            );
            return JsonResult.success(session);
        } catch (Exception e) {
            log.error("创建会话失败", e);
            return JsonResult.error("创建会话失败");
        }
    }

    @ApiOperation("获取会话详情")
    @GetMapping("/sessions/{sessionId}")
    public JsonResult<AiChatSession> getSession(@PathVariable Integer sessionId) {
        try {
            AiChatSession session = aiChatService.getSession(sessionId);
            if (session == null) {
                return JsonResult.error("会话不存在");
            }
            return JsonResult.success(session);
        } catch (Exception e) {
            log.error("获取会话详情失败", e);
            return JsonResult.error("获取会话详情失败");
        }
    }

    @ApiOperation("更新会话")
    @PutMapping("/sessions/{sessionId}")
    public JsonResult<AiChatSession> updateSession(
            @PathVariable Integer sessionId,
            @RequestBody UpdateSessionRequest request
    ) {
        try {
            AiChatSession session = aiChatService.updateSession(sessionId, request.getTitle(), request.getSystemPrompt());
            if (session == null) {
                return JsonResult.error("会话不存在");
            }
            return JsonResult.success(session);
        } catch (Exception e) {
            log.error("更新会话失败", e);
            return JsonResult.error("更新会话失败");
        }
    }

    @ApiOperation("删除会话")
    @DeleteMapping("/sessions/{sessionId}")
    public JsonResult<Void> deleteSession(@PathVariable Integer sessionId) {
        try {
            aiChatService.deleteSession(sessionId);
            return JsonResult.success(null);
        } catch (Exception e) {
            log.error("删除会话失败", e);
            return JsonResult.error("删除会话失败");
        }
    }

    @ApiOperation("获取会话消息列表")
    @GetMapping("/sessions/{sessionId}/messages")
    public JsonResult<List<AiChatMessage>> getSessionMessages(@PathVariable Integer sessionId) {
        try {
            return JsonResult.success(aiChatService.getSessionMessages(sessionId));
        } catch (Exception e) {
            log.error("获取会话消息失败", e);
            return JsonResult.error("获取会话消息失败");
        }
    }

    @ApiOperation("添加消息到会话")
    @PostMapping("/sessions/{sessionId}/messages")
    public JsonResult<AiChatMessage> addMessage(
            @PathVariable Integer sessionId,
            @RequestBody AddMessageRequest request
    ) {
        try {
            AiChatMessage message = aiChatService.addMessage(sessionId, request.getRole(), request.getContent());
            return JsonResult.success(message);
        } catch (Exception e) {
            log.error("添加消息失败", e);
            return JsonResult.error("添加消息失败");
        }
    }

    // ========== 系统提示词模板相关接口 ==========

    @ApiOperation("获取所有系统提示词模板")
    @GetMapping("/system-prompts")
    public JsonResult<List<AiSystemPromptTemplate>> getSystemPromptTemplates() {
        try {
            return JsonResult.success(aiChatService.getAllSystemPromptTemplates());
        } catch (Exception e) {
            log.error("获取系统提示词模板失败", e);
            return JsonResult.error("获取系统提示词模板失败");
        }
    }

    @ApiOperation("获取默认系统提示词模板")
    @GetMapping("/system-prompts/default")
    public JsonResult<AiSystemPromptTemplate> getDefaultSystemPromptTemplate() {
        try {
            return JsonResult.success(aiChatService.getDefaultSystemPromptTemplate());
        } catch (Exception e) {
            log.error("获取默认系统提示词模板失败", e);
            return JsonResult.error("获取默认系统提示词模板失败");
        }
    }

    // ========== 请求类 ==========

    public static class CreateSessionRequest {
        private String title;
        private String systemPrompt;
        private String provider;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSystemPrompt() {
            return systemPrompt;
        }

        public void setSystemPrompt(String systemPrompt) {
            this.systemPrompt = systemPrompt;
        }

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }
    }

    public static class UpdateSessionRequest {
        private String title;
        private String systemPrompt;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSystemPrompt() {
            return systemPrompt;
        }

        public void setSystemPrompt(String systemPrompt) {
            this.systemPrompt = systemPrompt;
        }
    }

    public static class AddMessageRequest {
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
