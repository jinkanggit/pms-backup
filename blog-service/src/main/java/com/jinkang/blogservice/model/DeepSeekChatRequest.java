package com.jinkang.blogservice.model;

import lombok.Data;

import java.util.List;

@Data
public class DeepSeekChatRequest {
    private String model;
    private List<Message> messages;
    private Double temperature;
    private Integer max_tokens;

    @Data
    public static class Message {
        private String role;
        private String content;
    }
}
