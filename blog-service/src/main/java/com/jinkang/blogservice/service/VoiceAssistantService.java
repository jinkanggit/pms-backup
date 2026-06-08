package com.jinkang.blogservice.service;

import java.util.Map;

public interface VoiceAssistantService {

    /**
     * 解析语音文本，提取结构化信息
     */
    Map<String, Object> parseVoiceText(String text, String provider);

    /**
     * 转写音频文件（降级方案）
     */
    String transcribeAudio(byte[] audioData, String format);
}
