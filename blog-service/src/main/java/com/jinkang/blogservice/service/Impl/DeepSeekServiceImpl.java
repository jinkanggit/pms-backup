package com.jinkang.blogservice.service.Impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jinkang.blogservice.model.ChatMessage;
import com.jinkang.blogservice.model.DeepSeekChatRequest;
import com.jinkang.blogservice.model.DeepSeekChatResponse;
import com.jinkang.blogservice.service.DeepSeekService;
import com.jinkang.blogservice.service.SystemConfigService;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.subject.support.SubjectThreadState;
import org.apache.shiro.util.ThreadState;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class DeepSeekServiceImpl implements DeepSeekService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekServiceImpl.class);

    private static final String DEFAULT_BASE_URL = "https://api.deepseek.com";
    private static final String DEFAULT_MODEL = "deepseek-chat";
    private static final Double DEFAULT_TEMPERATURE = 0.7;
    private static final Integer DEFAULT_MAX_TOKENS = 4096;

    // 七牛云百度搜索 API（国内可用，底层百度搜索，中文内容最佳）
    private static final String DEFAULT_SEARCH_BASE_URL = "https://api.qnaigc.com/v1";
    private static final String SEARCH_MODEL = "search";

    // 千问(Qwen)默认配置
    private static final String DEFAULT_QWEN_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1";
    private static final String DEFAULT_QWEN_MODEL = "qwen-plus";

    @Resource
    private SystemConfigService systemConfigService;

    private final RestTemplate restTemplate;

    // 专门用于搜索的RestTemplate，超时设置更长
    private final RestTemplate searchRestTemplate;

    // OkHttp客户端用于SSE
    private final OkHttpClient okHttpClient;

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

        // 搜索用的RestTemplate，设置更长的超时
        SimpleClientHttpRequestFactory searchFactory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setConnectTimeout(15000); // 连接超时15秒
                connection.setReadTimeout(30000); // 读取超时30秒
            }
        };
        this.searchRestTemplate = new RestTemplate(searchFactory);

        // 初始化OkHttp客户端
        this.okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.MINUTES)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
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
    public boolean isWebSearchEnabled() {
        String enabled = systemConfigService.getConfigValue("ai.deepseek.webSearchEnabled");
        return "true".equals(enabled);
    }

    /**
     * 获取搜索API Key（七牛云）
     */
    private String getSearchApiKey() {
        return systemConfigService.getConfigValue("ai.deepseek.searchApiKey");
    }

    /**
     * 获取搜索API Base URL
     */
    private String getSearchBaseUrl() {
        String baseUrl = systemConfigService.getConfigValue("ai.deepseek.searchBaseUrl");
        return (baseUrl == null || baseUrl.trim().isEmpty()) ? DEFAULT_SEARCH_BASE_URL : baseUrl.trim();
    }

    @Override
    public String chat(List<ChatMessage> messages) {
        return chat(messages, isWebSearchEnabled());
    }

    @Override
    public String chat(List<ChatMessage> messages, boolean webSearch) {
        if (!isEnabled()) {
            throw new RuntimeException("AI服务未启用，请在系统配置中启用DeepSeek AI服务");
        }

        String apiKey = getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("DeepSeek API Key未配置，请在系统配置中配置API Key");
        }

        // 如果启用联网搜索，先搜索并注入搜索结果到上下文
        List<ChatMessage> processedMessages = messages;
        if (webSearch) {
            processedMessages = augmentWithSearchResults(messages);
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
        for (ChatMessage msg : processedMessages) {
            DeepSeekChatRequest.Message message = new DeepSeekChatRequest.Message();
            message.setRole(msg.getRole());
            message.setContent(msg.getContent());
            requestMessages.add(message);
        }
        request.setMessages(requestMessages);

        HttpEntity<DeepSeekChatRequest> entity = new HttpEntity<>(request, headers);

        try {
            log.info("发送请求到DeepSeek API: {}, 联网搜索: {}", url, webSearch);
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

    /**
     * 使用七牛云百度搜索API搜索并注入搜索结果到对话上下文
     * 七牛云百度搜索API兼容OpenAI格式，model="search"
     * 文档: https://developer.qiniu.com/aitokenapi/
     */
    private List<ChatMessage> augmentWithSearchResults(List<ChatMessage> messages) {
        // 获取最后一条用户消息作为搜索查询
        String searchQuery = null;
        for (int i = messages.size() - 1; i >= 0; i--) {
            if ("user".equals(messages.get(i).getRole())) {
                searchQuery = messages.get(i).getContent();
                break;
            }
        }

        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            log.warn("未找到用户消息，跳过联网搜索");
            return messages;
        }

        try {
            String searchResults = searchWeb(searchQuery);
            if (searchResults != null && !searchResults.trim().isEmpty()) {
                List<ChatMessage> augmentedMessages = new ArrayList<>(messages);
                
                // 在用户消息前插入系统消息，包含搜索结果
                String systemContent = "以下是从互联网搜索到的相关信息，请参考这些信息来回答用户的问题。如果搜索结果与问题无关，可以忽略。\n\n"
                        + "【搜索结果】\n" + searchResults + "\n\n"
                        + "请基于以上搜索结果和你的知识，回答用户的问题。如果引用了搜索结果中的信息，请标注来源。";

                ChatMessage systemMessage = new ChatMessage("system", systemContent);
                augmentedMessages.add(0, systemMessage);

                log.info("联网搜索完成，已注入搜索结果到上下文，搜索结果长度: {}", searchResults.length());
                return augmentedMessages;
            } else {
                log.warn("联网搜索返回为空，将使用普通模式回答");
            }
        } catch (Exception e) {
            log.warn("联网搜索失败，将使用普通模式回答: {}", e.getMessage());
        }

        return messages;
    }

    /**
     * 调用七牛云百度搜索API进行网页搜索
     * 端点: POST /v1/search/web
     * 认证: Authorization: Bearer <API_KEY>
     * 请求体: {"query": "...", "max_results": 10, "search_type": "web"}
     * 底层使用百度搜索，中文内容最佳，国内可直接访问
     */
    private String searchWeb(String query) {
        try {
            String searchApiKey = getSearchApiKey();
            if (searchApiKey == null || searchApiKey.trim().isEmpty()) {
                log.warn("搜索API Key未配置，无法进行联网搜索。请在系统配置中填写七牛云API Key");
                return null;
            }

            String searchBaseUrl = getSearchBaseUrl();
            // 七牛云百度搜索API的正确端点是 /v1/search/web，不是 /v1/chat/completions
            String url = searchBaseUrl + "/search/web";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(searchApiKey);

            // 构造七牛云搜索API请求体
            // 参考文档: https://developer.qiniu.com/aitokenapi/
            java.util.Map<String, Object> searchBody = new java.util.HashMap<>();
            searchBody.put("query", query);
            searchBody.put("max_results", 10);
            searchBody.put("search_type", "web");

            HttpEntity<java.util.Map<String, Object>> entity = new HttpEntity<>(searchBody, headers);

            log.info("正在通过七牛云百度搜索API搜索: {}, URL: {}", query, url);
            ResponseEntity<java.util.Map> response = searchRestTemplate.postForEntity(url, entity, java.util.Map.class);

            log.info("搜索API响应状态: {}", response.getStatusCode());

            if (response.getBody() != null) {
                java.util.Map<String, Object> body = response.getBody();
                // 解析搜索结果，格式: {"results": [{"title": "...", "url": "...", "content": "...", "authority_score": 0.9, "date": "..."}]}
                Object resultsObj = body.get("results");
                if (resultsObj instanceof java.util.List) {
                    java.util.List<?> results = (java.util.List<?>) resultsObj;
                    if (!results.isEmpty()) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < results.size() && i < 10; i++) {
                            Object item = results.get(i);
                            if (item instanceof java.util.Map) {
                                java.util.Map<?, ?> result = (java.util.Map<?, ?>) item;
                                String title = result.get("title") != null ? result.get("title").toString() : "";
                                String content = result.get("content") != null ? result.get("content").toString() : "";
                                String resultUrl = result.get("url") != null ? result.get("url").toString() : "";
                                String date = result.get("date") != null ? result.get("date").toString() : "";

                                sb.append("【").append(i + 1).append("】");
                                if (!title.isEmpty()) sb.append(title);
                                if (!date.isEmpty()) sb.append(" (").append(date).append(")");
                                sb.append("\n");
                                if (!content.isEmpty()) sb.append(content).append("\n");
                                if (!resultUrl.isEmpty()) sb.append("来源: ").append(resultUrl).append("\n");
                                sb.append("\n");
                            }
                        }
                        String searchResult = sb.toString();
                        if (!searchResult.trim().isEmpty()) {
                            // 截取搜索结果，避免上下文过长
                            int maxLength = 4000;
                            if (searchResult.length() > maxLength) {
                                searchResult = searchResult.substring(0, maxLength) + "\n...(搜索结果已截断)";
                            }
                            log.info("搜索成功，获取到 {} 条结果", results.size());
                            return searchResult;
                        }
                    }
                }
                // 如果results字段不存在，尝试直接返回整个响应
                String rawBody = body.toString();
                if (!rawBody.isEmpty() && rawBody.length() > 10) {
                    log.info("搜索API返回了非标准格式，直接使用原始内容");
                    int maxLength = 4000;
                    if (rawBody.length() > maxLength) {
                        rawBody = rawBody.substring(0, maxLength) + "\n...(搜索结果已截断)";
                    }
                    return rawBody;
                }
            }
            log.warn("搜索API返回结果为空");
        } catch (Exception e) {
            log.error("七牛云百度搜索API调用失败: {}", e.getMessage(), e);
        }
        return null;
    }

    // ========== 千问(Qwen)相关方法 ==========

    @Override
    public boolean isQwenEnabled() {
        String enabled = systemConfigService.getConfigValue("ai.qwen.enabled");
        return "true".equals(enabled);
    }

    private String getQwenApiKey() {
        return systemConfigService.getConfigValue("ai.qwen.apiKey");
    }

    private String getQwenBaseUrl() {
        String baseUrl = systemConfigService.getConfigValue("ai.qwen.baseUrl");
        return (baseUrl == null || baseUrl.trim().isEmpty()) ? DEFAULT_QWEN_BASE_URL : baseUrl.trim();
    }

    private String getQwenModel() {
        String model = systemConfigService.getConfigValue("ai.qwen.model");
        return (model == null || model.trim().isEmpty()) ? DEFAULT_QWEN_MODEL : model.trim();
    }

    private Double getQwenTemperature() {
        String temp = systemConfigService.getConfigValue("ai.qwen.temperature");
        if (temp == null || temp.isEmpty()) {
            return DEFAULT_TEMPERATURE;
        }
        try {
            return Double.parseDouble(temp);
        } catch (NumberFormatException e) {
            return DEFAULT_TEMPERATURE;
        }
    }

    private Integer getQwenMaxTokens() {
        String tokens = systemConfigService.getConfigValue("ai.qwen.maxTokens");
        if (tokens == null || tokens.isEmpty()) {
            return DEFAULT_MAX_TOKENS;
        }
        try {
            return Integer.parseInt(tokens);
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_TOKENS;
        }
    }

    private boolean isQwenWebSearchEnabled() {
        String enabled = systemConfigService.getConfigValue("ai.qwen.webSearchEnabled");
        return "true".equals(enabled);
    }

    /**
     * 千问聊天接口
     * 兼容OpenAI Chat Completions格式，支持原生联网搜索（enable_search参数）
     * API文档: https://help.aliyun.com/zh/model-studio/
     */
    @Override
    public String qwenChat(List<ChatMessage> messages, boolean webSearch) {
        if (!isQwenEnabled()) {
            throw new RuntimeException("千问AI服务未启用，请在系统配置中启用");
        }

        String apiKey = getQwenApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new RuntimeException("千问API Key未配置，请在系统配置中配置");
        }

        boolean actualWebSearch = webSearch || isQwenWebSearchEnabled();
        String url = getQwenBaseUrl() + "/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // 构造请求体，使用Map以便添加enable_search等额外参数
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", getQwenModel());
        requestBody.put("temperature", getQwenTemperature());
        requestBody.put("max_tokens", getQwenMaxTokens());

        // 千问原生联网搜索：只需添加 enable_search 参数
        if (actualWebSearch) {
            requestBody.put("enable_search", true);
            // 可选：强制搜索（即使模型认为不需要搜索也会执行）
            // requestBody.put("search_options", Map.of("forced_search", true));
        }

        List<Map<String, String>> requestMessages = new ArrayList<>();
        for (ChatMessage msg : messages) {
            Map<String, String> message = new HashMap<>();
            message.put("role", msg.getRole());
            message.put("content", msg.getContent());
            requestMessages.add(message);
        }
        requestBody.put("messages", requestMessages);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            log.info("发送请求到千问API: {}, 联网搜索: {}, 模型: {}", url, actualWebSearch, getQwenModel());
            ResponseEntity<DeepSeekChatResponse> response = restTemplate.postForEntity(url, entity, DeepSeekChatResponse.class);

            if (response.getBody() != null && response.getBody().getChoices() != null
                    && !response.getBody().getChoices().isEmpty()) {
                return response.getBody().getChoices().get(0).getMessage().getContent();
            }
            throw new RuntimeException("千问API返回结果为空");
        } catch (Exception e) {
            log.error("调用千问API失败: {}", e.getMessage());
            throw new RuntimeException("调用千问API失败: " + e.getMessage());
        }
    }

    @Override
    public SseEmitter streamChat(List<ChatMessage> messages, boolean webSearch, String provider) {
        SseEmitter emitter = new SseEmitter(5 * 60 * 1000L); // 5分钟超时

        // 在新线程中绑定Shiro上下文，避免UnavailableSecurityManagerException
        final Subject subject = SecurityUtils.getSubject();
        final ThreadState threadState = new SubjectThreadState(subject);

        new Thread(() -> {
            threadState.bind();
            try {
                String apiKey;
                String baseUrl;
                String model;
                List<ChatMessage> processedMessages = messages;

                if ("qwen".equals(provider)) {
                    if (!isQwenEnabled()) {
                        throw new RuntimeException("千问AI服务未启用");
                    }
                    apiKey = getQwenApiKey();
                    baseUrl = getQwenBaseUrl();
                    model = getQwenModel();
                } else {
                    if (!isEnabled()) {
                        throw new RuntimeException("DeepSeek服务未启用");
                    }
                    apiKey = getApiKey();
                    baseUrl = getBaseUrl();
                    model = getModel();
                    
                    // 如果启用联网搜索，先搜索并注入搜索结果到上下文
                    if (webSearch) {
                        processedMessages = augmentWithSearchResults(messages);
                    }
                }

                // 构建请求体
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", model);
                requestBody.put("temperature", "qwen".equals(provider) ? getQwenTemperature() : getTemperature());
                requestBody.put("max_tokens", "qwen".equals(provider) ? getQwenMaxTokens() : getMaxTokens());
                requestBody.put("stream", true);

                // 千问原生联网搜索
                if ("qwen".equals(provider) && (webSearch || isQwenWebSearchEnabled())) {
                    requestBody.put("enable_search", true);
                }

                List<Map<String, String>> requestMessages = new ArrayList<>();
                for (ChatMessage msg : processedMessages) {
                    Map<String, String> msgMap = new HashMap<>();
                    msgMap.put("role", msg.getRole());
                    msgMap.put("content", msg.getContent());
                    requestMessages.add(msgMap);
                }
                requestBody.put("messages", requestMessages);

                // 构建OkHttp请求
                okhttp3.MediaType mediaType = okhttp3.MediaType.parse("application/json; charset=utf-8");
                okhttp3.RequestBody body = okhttp3.RequestBody.create(JSON.toJSONString(requestBody), mediaType);
                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(baseUrl + "/chat/completions")
                        .addHeader("Authorization", "Bearer " + apiKey)
                        .addHeader("Content-Type", "application/json")
                        .post(body)
                        .build();

                // 执行请求
                try (okhttp3.Response response = okHttpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        throw new IOException("Unexpected code " + response);
                    }

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(response.body().byteStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6);
                                if ("[DONE]".equals(data)) {
                                    break;
                                }
                                try {
                                    JSONObject json = JSON.parseObject(data);
                                    if (json.containsKey("choices")) {
                                        List<JSONObject> choices = json.getJSONArray("choices").toJavaList(JSONObject.class);
                                        if (choices != null && !choices.isEmpty()) {
                                            JSONObject choice = choices.get(0);
                                            JSONObject delta = choice.getJSONObject("delta");
                                            if (delta != null && delta.containsKey("content")) {
                                                String content = delta.getString("content");
                                                if (content != null) {
                                                    emitter.send(SseEmitter.event().data(content));
                                                }
                                            }
                                            // 检查是否完成
                                            if (choice.containsKey("finish_reason") && choice.getString("finish_reason") != null) {
                                                break;
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    // 忽略解析错误，继续
                                }
                            }
                        }
                    }
                }
                emitter.complete();
            } catch (Exception e) {
                log.error("SSE流式输出错误", e);
                emitter.completeWithError(e);
            } finally {
                threadState.clear();
            }
        }).start();

        return emitter;
    }

    @Override
    public void streamChatDirect(List<ChatMessage> messages, boolean webSearch, String provider, javax.servlet.http.HttpServletResponse httpResponse) {
        try {
            // 设置SSE响应头
            httpResponse.setContentType("text/event-stream");
            httpResponse.setCharacterEncoding("UTF-8");
            httpResponse.setHeader("Cache-Control", "no-cache");
            httpResponse.setHeader("Connection", "keep-alive");
            httpResponse.setHeader("X-Accel-Buffering", "no");
            // 禁用Servlet容器缓冲，确保每次flush都立即发送
            httpResponse.setBufferSize(0);

            String apiKey;
            String baseUrl;
            String model;
            List<ChatMessage> processedMessages = messages;

            if ("qwen".equals(provider)) {
                if (!isQwenEnabled()) {
                    throw new RuntimeException("千问AI服务未启用");
                }
                apiKey = getQwenApiKey();
                baseUrl = getQwenBaseUrl();
                model = getQwenModel();
            } else {
                if (!isEnabled()) {
                    throw new RuntimeException("DeepSeek服务未启用");
                }
                apiKey = getApiKey();
                baseUrl = getBaseUrl();
                model = getModel();

                if (webSearch) {
                    processedMessages = augmentWithSearchResults(messages);
                }
            }

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("temperature", "qwen".equals(provider) ? getQwenTemperature() : getTemperature());
            requestBody.put("max_tokens", "qwen".equals(provider) ? getQwenMaxTokens() : getMaxTokens());
            requestBody.put("stream", true);

            if ("qwen".equals(provider) && (webSearch || isQwenWebSearchEnabled())) {
                requestBody.put("enable_search", true);
            }

            List<Map<String, String>> requestMessages = new ArrayList<>();
            for (ChatMessage msg : processedMessages) {
                Map<String, String> msgMap = new HashMap<>();
                msgMap.put("role", msg.getRole());
                msgMap.put("content", msg.getContent());
                requestMessages.add(msgMap);
            }
            requestBody.put("messages", requestMessages);

            // 构建OkHttp请求
            okhttp3.MediaType mediaType = okhttp3.MediaType.parse("application/json; charset=utf-8");
            okhttp3.RequestBody body = okhttp3.RequestBody.create(JSON.toJSONString(requestBody), mediaType);
            okhttp3.Request request = new okhttp3.Request.Builder()
                    .url(baseUrl + "/chat/completions")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            // 使用ServletOutputStream直接写入字节，确保flush生效
            javax.servlet.ServletOutputStream outputStream = httpResponse.getOutputStream();

            // 执行请求并直接写入响应
            try (okhttp3.Response response = okHttpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorMsg = "AI API error: " + response.code();
                    outputStream.write(("data: {\"error\":\"" + errorMsg.replace("\"", "'") + "\"}\n\n").getBytes("UTF-8"));
                    outputStream.flush();
                    httpResponse.flushBuffer();
                    return;
                }

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(response.body().byteStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.startsWith("data: ")) {
                            String data = line.substring(6);
                            if ("[DONE]".equals(data)) {
                                outputStream.write("data: [DONE]\n\n".getBytes("UTF-8"));
                                outputStream.flush();
                                httpResponse.flushBuffer();
                                break;
                            }
                            try {
                                JSONObject json = JSON.parseObject(data);
                                if (json.containsKey("choices")) {
                                    List<JSONObject> choices = json.getJSONArray("choices").toJavaList(JSONObject.class);
                                    if (choices != null && !choices.isEmpty()) {
                                        JSONObject choice = choices.get(0);
                                        JSONObject delta = choice.getJSONObject("delta");
                                        if (delta != null && delta.containsKey("content")) {
                                            String content = delta.getString("content");
                                            if (content != null) {
                                                outputStream.write(("data: " + content + "\n\n").getBytes("UTF-8"));
                                                outputStream.flush();
                                                httpResponse.flushBuffer();
                                            }
                                        }
                                        if (choice.containsKey("finish_reason") && choice.getString("finish_reason") != null) {
                                            outputStream.write("data: [DONE]\n\n".getBytes("UTF-8"));
                                            outputStream.flush();
                                            httpResponse.flushBuffer();
                                            break;
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                // 忽略解析错误，继续
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("SSE流式输出错误", e);
            try {
                javax.servlet.ServletOutputStream outputStream = httpResponse.getOutputStream();
                outputStream.write(("data: {\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}\n\n").getBytes("UTF-8"));
                outputStream.flush();
                httpResponse.flushBuffer();
            } catch (Exception ignored) {
            }
        }
    }
}
