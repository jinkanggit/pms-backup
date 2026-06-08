package com.jinkang.blogservice.service.Impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jinkang.blogservice.model.ChatMessage;
import com.jinkang.blogservice.service.DeepSeekService;
import com.jinkang.blogservice.service.VoiceAssistantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class VoiceAssistantServiceImpl implements VoiceAssistantService {

    private static final Logger log = LoggerFactory.getLogger(VoiceAssistantServiceImpl.class);

    private static final String PARSE_SYSTEM_PROMPT = "你是一个个人信息提取助手。用户会通过语音输入一段话，你需要从中提取以下信息并以JSON格式返回：\n" +
            "- title: 事件标题（简洁概括，不超过20字）\n" +
            "- content: 核心内容描述\n" +
            "- startTime: 开始时间（ISO格式 yyyy-MM-ddTHH:mm:ss，如果用户说了具体时间）\n" +
            "- endTime: 结束时间（ISO格式，如果用户说了结束时间）\n" +
            "- category: 分类（WORK/PERSONAL/HEALTH/STUDY/FINANCE/SHOPPING/TRAVEL/FAMILY/SOCIAL/OTHER）\n" +
            "- priority: 优先级（URGENT/HIGH/MEDIUM/LOW）\n" +
            "- hasReminder: 是否需要提醒（boolean）\n" +
            "- reminderMinutesBefore: 提前多少分钟提醒（默认15）\n" +
            "- location: 地点（如果有）\n\n" +
            "如果某个字段无法从文本中推断，设为null。只返回JSON，不要其他内容。";

    private static final Set<String> VALID_CATEGORIES = new HashSet<>(Arrays.asList(
            "WORK", "PERSONAL", "HEALTH", "STUDY", "FINANCE", "SHOPPING", "TRAVEL", "FAMILY", "SOCIAL", "OTHER"));

    private static final Set<String> VALID_PRIORITIES = new HashSet<>(Arrays.asList(
            "URGENT", "HIGH", "MEDIUM", "LOW"));

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Resource
    private DeepSeekService deepSeekService;

    @Resource
    private com.jinkang.blogservice.service.SystemConfigService systemConfigService;

    private final RestTemplate asrRestTemplate;

    private static final String DEFAULT_ASR_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1";
    private static final String DEFAULT_ASR_MODEL = "qwen3-asr-flash";

    public VoiceAssistantServiceImpl() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(30000);
            }
        };
        this.asrRestTemplate = new RestTemplate(factory);
    }

    @Override
    public Map<String, Object> parseVoiceText(String text, String provider) {
        if (text == null || text.trim().isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("rawText", text);
            result.put("title", null);
            result.put("content", null);
            result.put("startTime", null);
            result.put("endTime", null);
            result.put("category", "OTHER");
            result.put("priority", "MEDIUM");
            result.put("hasReminder", false);
            result.put("reminderMinutesBefore", 15);
            result.put("location", null);
            return result;
        }

        try {
            String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String userPrompt = "当前时间：" + currentTime + " (Asia/Shanghai)\n\n用户语音输入：" + text;

            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new ChatMessage("system", PARSE_SYSTEM_PROMPT));
            messages.add(new ChatMessage("user", userPrompt));

            String llmResponse;
            if ("qwen".equals(provider) && deepSeekService.isQwenEnabled()) {
                llmResponse = deepSeekService.qwenChat(messages, false);
            } else {
                llmResponse = deepSeekService.chat(messages, false);
            }

            return parseLlmResponse(llmResponse, text);
        } catch (Exception e) {
            log.error("语音文本解析失败: {}", e.getMessage());
            Map<String, Object> result = new HashMap<>();
            result.put("rawText", text);
            result.put("title", text.length() > 20 ? text.substring(0, 20) : text);
            result.put("content", text);
            result.put("startTime", null);
            result.put("endTime", null);
            result.put("category", "OTHER");
            result.put("priority", "MEDIUM");
            result.put("hasReminder", false);
            result.put("reminderMinutesBefore", 15);
            result.put("location", null);
            return result;
        }
    }

    @Override
    public String transcribeAudio(byte[] audioData, String format) {
        try {
            // 读取ASR配置，优先使用独立配置，未配置时回退到千问配置
            String apiKey = getAsrApiKey();
            String baseUrl = getAsrBaseUrl();
            String model = getAsrModel();

            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("语音识别API Key未配置，请在系统配置中配置语音识别或千问API Key");
            }

            // 使用 qwen3-asr-flash 模型的 OpenAI 兼容接口
            // 端点: /compatible-mode/v1/chat/completions
            // 音频通过 Base64 编码在 messages 中传入
            String url = baseUrl + "/chat/completions";
            log.info("调用阿里云语音识别: url={}, model={}", url, model);

            // 将音频数据转为Base64 Data URL
            String mimeType = "audio/webm";
            if (format != null) {
                switch (format.toLowerCase()) {
                    case "wav": mimeType = "audio/wav"; break;
                    case "mp3": mimeType = "audio/mpeg"; break;
                    case "ogg": mimeType = "audio/ogg"; break;
                    case "opus": mimeType = "audio/opus"; break;
                    default: mimeType = "audio/webm"; break;
                }
            }
            String base64Audio = Base64.getEncoder().encodeToString(audioData);
            String dataUrl = "data:" + mimeType + ";base64," + base64Audio;

            // 构建请求体 - qwen3-asr-flash 使用 chat completions 格式
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);

            // 构建 messages
            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");

            Map<String, Object> audioContent = new HashMap<>();
            audioContent.put("type", "input_audio");

            Map<String, Object> inputAudio = new HashMap<>();
            inputAudio.put("data", dataUrl);
            audioContent.put("input_audio", inputAudio);

            userMessage.put("content", Collections.singletonList(audioContent));
            requestBody.put("messages", Collections.singletonList(userMessage));

            // asr_options
            Map<String, Object> asrOptions = new HashMap<>();
            asrOptions.put("language", "zh");
            requestBody.put("asr_options", asrOptions);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = asrRestTemplate.postForEntity(url, entity, Map.class);
            if (response.getBody() != null) {
                Map body = response.getBody();
                // 解析 chat completions 响应格式
                if (body.containsKey("choices") && body.get("choices") instanceof List) {
                    List<Map> choices = (List<Map>) body.get("choices");
                    if (!choices.isEmpty()) {
                        Map message = (Map) choices.get(0).get("message");
                        if (message != null && message.containsKey("content")) {
                            String text = (String) message.get("content");
                            log.info("阿里云语音识别成功，文本长度: {}", text != null ? text.length() : 0);
                            return text;
                        }
                    }
                }
                // 兼容旧格式 /v1/audio/transcriptions 响应
                if (body.containsKey("text")) {
                    String text = (String) body.get("text");
                    log.info("阿里云语音识别成功(transcriptions格式)，文本长度: {}", text != null ? text.length() : 0);
                    return text;
                }
            }
            throw new RuntimeException("语音识别返回结果为空");
        } catch (Exception e) {
            log.error("阿里云语音识别失败: {}", e.getMessage());
            throw new RuntimeException("语音识别失败: " + e.getMessage());
        }
    }

    /**
     * 获取ASR API Key：优先使用独立配置asr.apiKey，未配置时回退到千问apiKey
     */
    private String getAsrApiKey() {
        String apiKey = systemConfigService.getConfigValue("asr.apiKey");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }
        // 回退到千问API Key
        return systemConfigService.getConfigValue("ai.qwen.apiKey");
    }

    /**
     * 获取ASR基础URL
     */
    private String getAsrBaseUrl() {
        String baseUrl = systemConfigService.getConfigValue("asr.baseUrl");
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            return baseUrl.trim();
        }
        return DEFAULT_ASR_BASE_URL;
    }

    /**
     * 获取ASR模型名称
     */
    private String getAsrModel() {
        String model = systemConfigService.getConfigValue("asr.model");
        if (model != null && !model.trim().isEmpty()) {
            return model.trim();
        }
        return DEFAULT_ASR_MODEL;
    }

    /**
     * 检查ASR是否已配置
     */
    public boolean isAsrConfigured() {
        String apiKey = getAsrApiKey();
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    /**
     * 获取系统配置值（供Controller调用）
     */
    public String getSystemConfigValue(String key) {
        return systemConfigService.getConfigValue(key);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseLlmResponse(String llmResponse, String rawText) {
        try {
            String jsonStr = extractJson(llmResponse);
            Map<String, Object> parsed = objectMapper.readValue(jsonStr, Map.class);

            Map<String, Object> result = new HashMap<>();
            result.put("rawText", rawText);
            result.put("title", parsed.get("title"));
            result.put("content", parsed.get("content"));
            result.put("startTime", validateTime(parsed.get("startTime")));
            result.put("endTime", validateTime(parsed.get("endTime")));
            result.put("category", validateCategory(parsed.get("category")));
            result.put("priority", validatePriority(parsed.get("priority")));
            result.put("hasReminder", parsed.get("hasReminder") instanceof Boolean ? (Boolean) parsed.get("hasReminder") : false);
            result.put("reminderMinutesBefore", parsed.get("reminderMinutesBefore") instanceof Number ?
                    ((Number) parsed.get("reminderMinutesBefore")).intValue() : 15);
            result.put("location", parsed.get("location"));

            return result;
        } catch (Exception e) {
            log.warn("LLM返回JSON解析失败，使用fallback: {}", e.getMessage());
            Map<String, Object> result = new HashMap<>();
            result.put("rawText", rawText);
            result.put("title", rawText.length() > 20 ? rawText.substring(0, 20) : rawText);
            result.put("content", rawText);
            result.put("startTime", null);
            result.put("endTime", null);
            result.put("category", "OTHER");
            result.put("priority", "MEDIUM");
            result.put("hasReminder", false);
            result.put("reminderMinutesBefore", 15);
            result.put("location", null);
            return result;
        }
    }

    private String extractJson(String text) {
        if (text == null) return "{}";
        // 尝试提取 ```json ... ``` 中的内容
        Pattern codeBlockPattern = Pattern.compile("```(?:json)?\\s*\\n?([\\s\\S]*?)\\n?```");
        Matcher matcher = codeBlockPattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        // 尝试提取 { ... } JSON对象
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text.trim();
    }

    private String validateTime(Object timeObj) {
        if (timeObj == null) return null;
        String timeStr = timeObj.toString().trim();
        if (timeStr.isEmpty() || "null".equals(timeStr)) return null;
        try {
            LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
            return timeStr;
        } catch (Exception ignored) {}
        try {
            LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        } catch (Exception ignored) {}
        try {
            LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            return LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        } catch (Exception ignored) {}
        log.warn("无法解析时间: {}", timeStr);
        return null;
    }

    private String validateCategory(Object categoryObj) {
        if (categoryObj == null) return "OTHER";
        String category = categoryObj.toString().toUpperCase().trim();
        return VALID_CATEGORIES.contains(category) ? category : "OTHER";
    }

    private String validatePriority(Object priorityObj) {
        if (priorityObj == null) return "MEDIUM";
        String priority = priorityObj.toString().toUpperCase().trim();
        return VALID_PRIORITIES.contains(priority) ? priority : "MEDIUM";
    }
}
