package com.jinkang.blogservice.service;

import com.jinkang.blogservice.model.ChatMessage;

import java.util.List;

public interface DeepSeekService {
    
    boolean isEnabled();
    
    String getApiKey();
    
    String getBaseUrl();
    
    String getModel();
    
    Double getTemperature();
    
    Integer getMaxTokens();
    
    String chat(List<ChatMessage> messages);
}
