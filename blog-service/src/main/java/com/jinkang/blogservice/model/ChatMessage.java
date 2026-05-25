package com.jinkang.blogservice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessage {
    private String id;
    private String role;
    private String content;
    private LocalDateTime timestamp;

    public ChatMessage() {
    }

    public ChatMessage(String role, String content) {
        this.id = java.util.UUID.randomUUID().toString();
        this.role = role;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }
}
