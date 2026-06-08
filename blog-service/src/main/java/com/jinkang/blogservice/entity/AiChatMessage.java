package com.jinkang.blogservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity(name = "ai_chat_message")
@JsonIgnoreProperties(value = {"hibernateLazyInitializer"})
public class AiChatMessage extends IDEntity {

    /**
     * 会话ID
     */
    @Column(name = "session_id", nullable = false)
    private Integer sessionId;

    /**
     * 角色：user/assistant
     */
    @Column(name = "role", nullable = false, length = 20)
    private String role;

    /**
     * 消息内容
     */
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;
}
