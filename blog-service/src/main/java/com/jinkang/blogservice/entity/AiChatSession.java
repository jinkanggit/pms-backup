package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity(name = "ai_chat_session")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class AiChatSession extends IDEntity {

    /**
     * 会话标题
     */
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    /**
     * 系统提示词
     */
    @Column(name = "system_prompt", columnDefinition = "TEXT")
    private String systemPrompt;

    /**
     * AI提供商：deepseek/qwen
     */
    @Column(name = "provider", length = 50)
    private String provider;
}
