package com.jinkang.blogservice.service.Impl;

import com.jinkang.blogservice.model.ChatMessage;
import com.jinkang.blogservice.model.DeepSeekChatRequest;
import com.jinkang.blogservice.model.DeepSeekChatResponse;
import com.jinkang.blogservice.service.DeepSeekService;
import com.jinkang.blogservice.service.SystemConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;

@Service
public class DeepSeekServiceImpl implements DeepSeekService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekServiceImpl.class);

    private static final String DEFAULT_BASE_URL = "https://api.deepseek.com";
    private static final String DEFAULT_MODEL = "deepseek-chat";
    private static final Double DEFAULT_TEMPERATURE = 0.7;
    private static final Integer DEFAULT_MAX_TOKENS = 4096;

    @Resource
    private SystemConfigService systemConfigService;

    private final RestTemplate restTemplate;

    public DeepSeekServiceImpl() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setConnectTimeout(10000); // 连接超时10秒
                connection.setReadTimeout(60000); // 读取超时60秒
            }
        };
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    public boolean isEnabled() {
        String enabled = systemConfigService.getConfigValue("ai.deepseek.enabled");
        return "true".equals(enabled);
    }

    @Override
    public String getApiKey() {
        return systemConfigService.getConfigValue("ai.deepseek.apiKey");
    }

    @Override
    public String getBaseUrl() {
        String baseUrl = systemConfigService.getConfigValue("ai.deepseek.baseUrl");
        return (baseUrl == null || baseUrl.isEmpty()) ? DEFAULT_BASE_URL : baseUrl;
    }

    @Override
    public String getModel() {
        String model = systemConfigService.getConfigValue("ai.deepseek.model");
        return (model == null || model.isEmpty()) ? DEFAULT_MODEL : model;
    }

    @Override
    public Double getTemperature() {
        String temp = systemConfigService.getConfigValue("ai.deepseek.temperature");
        if (temp == null || temp.isEmpty()) {
            return DEFAULT_TEMPERATURE;
        }
        try {
            return Double.parseDouble(temp);
        } catch (NumberFormatException e) {
            return DEFAULT_TEMPERATURE;
        }
    }

    @Override
    public Integer getMaxTokens() {
        String tokens = systemConfigService.getConfigValue("ai.deepseek.maxTokens");
        if (tokens == null || tokens.isEmpty()) {
            return DEFAULT_MAX_TOKENS;
        }
        try {
            return Integer.parseInt(tokens);
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_TOKENS;
        }
    }

    @Override
    public String chat(List<ChatMessage> messages) {
        if (!isEnabled()) {
            throw new RuntimeException("AI服务未启用，请在系统配置中启用DeepSeek AI服务");
        }

        String apiKey = getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("DeepSeek API Key未配置，请在系统配置中配置API Key");
        }

        String url = getBaseUrl() + "/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        DeepSeekChatRequest request = new DeepSeekChatRequest();
        request.setModel(getModel());
        request.setTemperature(getTemperature());
        request.setMax_tokens(getMaxTokens());

        List<DeepSeekChatRequest.Message> requestMessages = new ArrayList<>();
        for (ChatMessage msg : messages) {
            DeepSeekChatRequest.Message message = new DeepSeekChatRequest.Message();
            message.setRole(msg.getRole());
            message.setContent(msg.getContent());
            requestMessages.add(message);
        }
        request.setMessages(requestMessages);

        HttpEntity<DeepSeekChatRequest> entity = new HttpEntity<>(request, headers);

        try {
            log.info("发送请求到DeepSeek API: {}", url);
            ResponseEntity<DeepSeekChatResponse> response = restTemplate.postForEntity(url, entity, DeepSeekChatResponse.class);
            
            if (response.getBody() != null && response.getBody().getChoices() != null 
                    && !response.getBody().getChoices().isEmpty()) {
                return response.getBody().getChoices().get(0).getMessage().getContent();
            }
            throw new RuntimeException("DeepSeek API返回结果为空");
        } catch (Exception e) {
            log.error("调用DeepSeek API失败: {}", e.getMessage());
            throw new RuntimeException("调用DeepSeek API失败: " + e.getMessage());
        }
    }
}
