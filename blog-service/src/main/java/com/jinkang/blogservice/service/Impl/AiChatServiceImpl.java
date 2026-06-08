package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.entity.AiChatMessage;
import com.jinkang.blogservice.entity.AiChatSession;
import com.jinkang.blogservice.entity.AiSystemPromptTemplate;
import com.jinkang.blogservice.repository.AiChatMessageRepository;
import com.jinkang.blogservice.repository.AiChatSessionRepository;
import com.jinkang.blogservice.repository.AiSystemPromptTemplateRepository;
import com.jinkang.blogservice.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private AiChatSessionRepository sessionRepository;

    @Autowired
    private AiChatMessageRepository messageRepository;

    @Autowired
    private AiSystemPromptTemplateRepository templateRepository;

    @Override
    public List<AiChatSession> getAllSessions() {
        return sessionRepository.findAllByOrderByUpdateTimeDesc();
    }

    @Override
    public AiChatSession createSession(String title, String systemPrompt, String provider) {
        AiChatSession session = new AiChatSession();
        session.setTitle(title != null ? title : "新对话");
        session.setSystemPrompt(systemPrompt);
        session.setProvider(provider != null ? provider : "deepseek");
        return sessionRepository.save(session);
    }

    @Override
    public AiChatSession getSession(Integer sessionId) {
        return sessionRepository.findById(sessionId).orElse(null);
    }

    @Override
    public AiChatSession updateSession(Integer sessionId, String title, String systemPrompt) {
        AiChatSession session = sessionRepository.findById(sessionId).orElse(null);
        if (session != null) {
            if (title != null) {
                session.setTitle(title);
            }
            if (systemPrompt != null) {
                session.setSystemPrompt(systemPrompt);
            }
            return sessionRepository.save(session);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteSession(Integer sessionId) {
        messageRepository.deleteBySessionId(sessionId);
        sessionRepository.deleteById(sessionId);
    }

    @Override
    public List<AiChatMessage> getSessionMessages(Integer sessionId) {
        return messageRepository.findBySessionIdOrderByCreateTimeAsc(sessionId);
    }

    @Override
    public AiChatMessage addMessage(Integer sessionId, String role, String content) {
        AiChatMessage message = new AiChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        return messageRepository.save(message);
    }

    @Override
    public List<AiSystemPromptTemplate> getAllSystemPromptTemplates() {
        return templateRepository.findAllByOrderBySortOrderAsc();
    }

    @Override
    public AiSystemPromptTemplate getDefaultSystemPromptTemplate() {
        return templateRepository.findByIsDefaultTrue().orElse(null);
    }
}
