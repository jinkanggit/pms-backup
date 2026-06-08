package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.ChatMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface DeepSeekService {
    
    boolean isEnabled();
    
    String getApiKey();
    
    String getBaseUrl();
    
    String getModel();
    
    Double getTemperature();
    
    Integer getMaxTokens();
    
    boolean isWebSearchEnabled();
    
    String chat(List<ChatMessage> messages);
    
    String chat(List<ChatMessage> messages, boolean webSearch);
    
    // ========== 千问(Qwen)相关方法 ==========
    
    boolean isQwenEnabled();
    
    String qwenChat(List<ChatMessage> messages, boolean webSearch);
    
    // ========== 流式输出相关方法 ==========
    
    SseEmitter streamChat(List<ChatMessage> messages, boolean webSearch, String provider);

    void streamChatDirect(List<ChatMessage> messages, boolean webSearch, String provider, HttpServletResponse response);
}
