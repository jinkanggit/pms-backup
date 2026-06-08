package com.jinkang.blogservice.service;

import com.jinkang.blogservice.entity.AiChatMessage;
import com.jinkang.blogservice.entity.AiChatSession;
import com.jinkang.blogservice.entity.AiSystemPromptTemplate;

import java.util.List;

public interface AiChatService {

    List<AiChatSession> getAllSessions();

    AiChatSession createSession(String title, String systemPrompt, String provider);

    AiChatSession getSession(Integer sessionId);

    AiChatSession updateSession(Integer sessionId, String title, String systemPrompt);

    void deleteSession(Integer sessionId);

    List<AiChatMessage> getSessionMessages(Integer sessionId);

    AiChatMessage addMessage(Integer sessionId, String role, String content);

    List<AiSystemPromptTemplate> getAllSystemPromptTemplates();

    AiSystemPromptTemplate getDefaultSystemPromptTemplate();
}
