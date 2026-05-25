package com.jinkang.blogservice.service.Impl;

import com.alibaba.fastjson.JSONArray;
import com.jinkang.blogservice.entity.PersonalEvent;
import com.jinkang.blogservice.entity.ScheduledTaskConfig;
import com.jinkang.blogservice.entity.ScheduledTaskLog;
import com.jinkang.blogservice.enumerate.EventStatusEnum;
import com.jinkang.blogservice.model.WeatherVO;
import com.jinkang.blogservice.repository.PersonalEventRepository;
import com.jinkang.blogservice.repository.ScheduledTaskConfigRepository;
import com.jinkang.blogservice.repository.ScheduledTaskLogRepository;
import com.jinkang.blogservice.config.ScheduledTaskConfiguration;
import com.jinkang.blogservice.service.EmailService;
import com.jinkang.blogservice.service.ScheduledTaskService;
import com.jinkang.blogservice.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduledTaskServiceImpl implements ScheduledTaskService {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTaskServiceImpl.class);

    @Resource
    private ScheduledTaskConfigRepository configRepository;

    @Resource
    private ScheduledTaskLogRepository logRepository;

    @Resource
    private WeatherService weatherService;

    @Resource
    private PersonalEventRepository personalEventRepository;

    @Resource
    private EmailService emailService;

    @Resource
    private ScheduledTaskConfiguration scheduledTaskConfiguration;

    @Override
    public ScheduledTaskConfig getConfig() {
        return configRepository.findTopByOrderByIdAsc().orElseGet(() -> {
            ScheduledTaskConfig defaultConfig = new ScheduledTaskConfig();
            defaultConfig.setTaskName("每日邮件推送");
            defaultConfig.setEnabled(false);
            defaultConfig.setIncludeWeather(true);
            defaultConfig.setIncludeEvents(true);
            defaultConfig.setEventStatusFilter("[\"PENDING\",\"IN_PROGRESS\",\"OVERDUE\"]");
            defaultConfig.setCronExpression("0 0 8 * * ?");
            defaultConfig.setIntervalType("CRON");
            defaultConfig.setEmailSubject("【每日推送】您的日程与天气");
            return defaultConfig;
        });
    }

    @Override
    @Transactional
    public ScheduledTaskConfig saveConfig(ScheduledTaskConfig config) {
        log.info("保存定时任务配置: taskName={}, enabled={}, includeWeather={}, includeEvents={}",
                config.getTaskName(), config.getEnabled(), config.getIncludeWeather(), config.getIncludeEvents());

        ScheduledTaskConfig existing = configRepository.findTopByOrderByIdAsc().orElse(null);
        if (existing != null) {
            config.setId(existing.getId());
        }
        ScheduledTaskConfig saved = configRepository.save(config);

        // 保存后重新调度任务
        scheduledTaskConfiguration.scheduleTaskFromDatabase();

        return saved;
    }

    @Override
    public void triggerNow() {
        log.info("手动触发定时任务执行");
        executeScheduledTask();
    }

    @Override
    public ScheduledTaskConfig getTaskStatus() {
        return getConfig();
    }

    @Override
    public List<ScheduledTaskLog> getLogs() {
        ScheduledTaskConfig config = getConfig();
        if (config.getId() != null) {
            return logRepository.findByTaskIdOrderByExecuteTimeDesc(config.getId());
        }
        return new ArrayList<>();
    }

    @Override
    public void executeScheduledTask() {
        ScheduledTaskConfig config = getConfig();
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            log.info("定时任务未启用，跳过执行");
            return;
        }

        log.info("========== 开始执行定时任务 ==========");
        ScheduledTaskLog taskLog = new ScheduledTaskLog();
        taskLog.setTaskId(config.getId());
        taskLog.setExecuteTime(LocalDateTime.now());

        try {
            String content = buildEmailContent(config);
            String recipient = config.getRecipientEmail();
            String subject = config.getEmailSubject() != null ? config.getEmailSubject() : "【每日推送】您的日程与天气";

            if (recipient == null || recipient.trim().isEmpty()) {
                log.warn("未配置收件人邮箱，跳过邮件发送");
                taskLog.setStatus("FAILED");
                taskLog.setErrorMessage("未配置收件人邮箱");
            } else {
                log.info("发送定时邮件到: {}", recipient);
                String[] emails = recipient.split(",");
                for (String email : emails) {
                    String trimmedEmail = email.trim();
                    if (!trimmedEmail.isEmpty()) {
                        emailService.sendHtmlEmail(trimmedEmail, subject, content);
                        log.info("邮件发送成功: {}", trimmedEmail);
                    }
                }
                taskLog.setStatus("SUCCESS");
            }
        } catch (Exception e) {
            log.error("定时任务执行失败", e);
            taskLog.setStatus("FAILED");
            taskLog.setErrorMessage(e.getMessage());
        }

        logRepository.save(taskLog);
        log.info("========== 定时任务执行完成 ==========");
    }

    /**
     * 组装邮件HTML内容
     */
    private String buildEmailContent(ScheduledTaskConfig config) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\">");
        html.append("<style>");
        html.append("body{font-family:'Microsoft YaHei',Arial,sans-serif;color:#333;line-height:1.8;margin:0;padding:20px;background:#f5f7fa;}");
        html.append(".container{width:100%;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 12px rgba(0,0,0,0.1);}");
        html.append(".header{background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;padding:24px;text-align:center;}");
        html.append(".header h2{margin:0;font-size:20px;}");
        html.append(".header p{margin:8px 0 0;font-size:13px;opacity:.9;}");
        html.append(".section{padding:20px 24px;border-bottom:1px solid #eee;}");
        html.append(".section:last-child{border-bottom:none;}");
        html.append(".section h3{margin:0 0 12px;font-size:16px;color:#667eea;border-left:3px solid #667eea;padding-left:10px;}");
        html.append(".weather-info{display:flex;align-items:center;gap:16px;flex-wrap:wrap;}");
        html.append(".weather-main{display:flex;align-items:center;gap:12px;padding:12px 16px;background:linear-gradient(135deg,#e8f0fe,#d4e4fc);border-radius:8px;margin-bottom:12px;}");
        html.append(".weather-main .weather-icon{font-size:36px;}");
        html.append(".weather-main .weather-desc{font-size:18px;font-weight:600;color:#1a56db;}");
        html.append(".weather-main .weather-temp{font-size:28px;font-weight:bold;color:#e65100;margin-left:8px;}");
        html.append(".weather-item{background:#f0f4ff;padding:8px 16px;border-radius:6px;font-size:14px;}");
        html.append(".weather-forecast{margin-top:12px;}");
        html.append(".forecast-row{display:flex;justify-content:space-between;align-items:center;padding:8px 0;font-size:13px;border-bottom:1px dashed #e8e8e8;}");
        html.append(".forecast-row .forecast-date{min-width:90px;}");
        html.append(".forecast-row .forecast-desc{min-width:80px;color:#555;}");
        html.append(".forecast-row .forecast-temp{min-width:110px;text-align:right;}");
        html.append(".event-table{width:100%;border-collapse:collapse;font-size:13px;}");
        html.append(".event-table th{background:#f5f7fa;padding:8px 10px;text-align:left;font-weight:600;}");
        html.append(".event-table td{padding:8px 10px;border-bottom:1px solid #eee;}");
        html.append(".status-tag{display:inline-block;padding:2px 8px;border-radius:10px;font-size:11px;}");
        html.append(".status-PENDING{background:#fff3e0;color:#e65100;}");
        html.append(".status-IN_PROGRESS{background:#e3f2fd;color:#1565c0;}");
        html.append(".status-COMPLETED{background:#e8f5e9;color:#2e7d32;}");
        html.append(".status-CANCELLED{background:#fce4ec;color:#c62828;}");
        html.append(".status-OVERDUE{background:#f3e5f5;color:#7b1fa2;}");
        html.append(".priority-HIGH{color:#d32f2f;font-weight:bold;}");
        html.append(".priority-MEDIUM{color:#f57c00;}");
        html.append(".priority-LOW{color:#388e3c;}");
        html.append(".footer{text-align:center;padding:16px;font-size:11px;color:#999;background:#f5f7fa;}");
        html.append("</style></head><body>");
        html.append("<div class=\"container\">");
        html.append("<div class=\"header\"><h2>").append(config.getEmailSubject() != null ? config.getEmailSubject() : "每日推送").append("</h2>");
        html.append("<p>").append(LocalDateTime.now().toLocalDate()).append("</p></div>");

        // 天气部分
        if (Boolean.TRUE.equals(config.getIncludeWeather())) {
            html.append("<div class=\"section\"><h3>今日天气</h3>");
            try {
                WeatherVO weather = weatherService.getCurrentWeather();

                // 主要天气信息（天气描述 + 温度）
                String weatherIcon = getWeatherIcon(weather.getWeathercode());
                String weatherDesc = getWeatherDescription(weather.getWeathercode());
                html.append("<div class=\"weather-main\">");
                html.append("<span class=\"weather-icon\">").append(weatherIcon).append("</span>");
                html.append("<span class=\"weather-desc\">").append(weatherDesc).append("</span>");
                html.append("<span class=\"weather-temp\">").append(weather.getTemperature() != null ? weather.getTemperature() + "°C" : "").append("</span>");
                html.append("</div>");

                // 次要信息
                html.append("<div class=\"weather-info\">");
                html.append("<div class=\"weather-item\">湿度: ").append(weather.getHumidity() != null ? weather.getHumidity() + "%" : "N/A").append("</div>");
                html.append("<div class=\"weather-item\">风速: ").append(weather.getWindspeed() != null ? weather.getWindspeed() + " km/h" : "N/A").append("</div>");
                html.append("<div class=\"weather-item\">地点: ").append(weather.getLocation() != null ? weather.getLocation() : "N/A").append("</div>");
                html.append("</div>");

                // 未来预报
                if (weather.getForecast() != null && !weather.getForecast().isEmpty()) {
                    html.append("<div class=\"weather-forecast\"><strong>未来天气:</strong>");
                    for (WeatherVO.DailyForecast f : weather.getForecast()) {
                        html.append("<div class=\"forecast-row\">");
                        html.append("<span class=\"forecast-date\">").append(f.getDate()).append("</span>");
                        html.append("<span class=\"forecast-desc\">").append(getWeatherIcon(f.getWeathercode())).append(" ").append(getWeatherDescription(f.getWeathercode())).append("</span>");
                        html.append("<span class=\"forecast-temp\">").append(f.getTemperatureMax()).append("°C / ").append(f.getTemperatureMin()).append("°C</span>");
                        html.append("</div>");
                    }
                    html.append("</div>");
                }
            } catch (Exception e) {
                log.error("获取天气数据失败", e);
                html.append("<p style=\"color:#999;\">天气数据获取失败</p>");
            }
            html.append("</div>");
        }

        // 事务部分
        if (Boolean.TRUE.equals(config.getIncludeEvents())) {
            html.append("<div class=\"section\"><h3>待处理事务</h3>");
            try {
                List<String> statusFilter = parseStatusFilter(config.getEventStatusFilter());
                List<PersonalEvent> allEvents = new ArrayList<>();

                for (String status : statusFilter) {
                    try {
                        EventStatusEnum statusEnum = EventStatusEnum.valueOf(status);
                        List<PersonalEvent> events = personalEventRepository.findByStatusAndIsDeletedFalse(statusEnum);
                        allEvents.addAll(events);
                    } catch (IllegalArgumentException e) {
                        log.warn("无效的状态值: {}", status);
                    }
                }

                // 按优先级和时间排序
                allEvents.sort((a, b) -> {
                    if (a.getStartTime() == null && b.getStartTime() == null) return 0;
                    if (a.getStartTime() == null) return 1;
                    if (b.getStartTime() == null) return -1;
                    return a.getStartTime().compareTo(b.getStartTime());
                });

                if (allEvents.isEmpty()) {
                    html.append("<p style=\"color:#999;\">暂无待处理事务</p>");
                } else {
                    html.append("<table class=\"event-table\">");
                    html.append("<tr><th>事务标题</th><th>状态</th><th>优先级</th><th>开始时间</th><th>结束时间</th></tr>");
                    for (PersonalEvent event : allEvents) {
                        html.append("<tr>");
                        html.append("<td>").append(escapeHtml(event.getEventTitle())).append("</td>");
                        html.append("<td><span class=\"status-tag status-").append(event.getStatus()).append("\">")
                                .append(event.getStatus() != null ? event.getStatus().getData() : "-").append("</span></td>");
                        html.append("<td class=\"priority-").append(event.getPriority()).append("\">")
                                .append(event.getPriority() != null ? event.getPriority().getData() : "-").append("</td>");
                        html.append("<td>").append(event.getStartTime() != null ? event.getStartTime().toLocalDate().toString() : "-").append("</td>");
                        html.append("<td>").append(event.getEndTime() != null ? event.getEndTime().toLocalDate().toString() : "-").append("</td>");
                        html.append("</tr>");
                    }
                    html.append("</table>");
                }
            } catch (Exception e) {
                log.error("获取事务数据失败", e);
                html.append("<p style=\"color:#999;\">事务数据获取失败</p>");
            }
            html.append("</div>");
        }

        html.append("<div class=\"footer\">此邮件由系统定时发送 · ").append(LocalDateTime.now().toLocalDate()).append("</div>");
        html.append("</div></body></html>");

        return html.toString();
    }

    /**
     * 解析状态筛选JSON数组
     */
    private List<String> parseStatusFilter(String filter) {
        List<String> result = new ArrayList<>();
        if (filter == null || filter.trim().isEmpty()) {
            return result;
        }
        try {
            JSONArray array = JSONArray.parseArray(filter);
            for (int i = 0; i < array.size(); i++) {
                result.add(array.getString(i));
            }
        } catch (Exception e) {
            log.warn("解析事件状态筛选条件失败: {}", filter, e);
        }
        return result;
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /**
     * 根据open-meteo天气代码获取中文描述
     * @see <a href="https://open-meteo.com/en/docs">WMO Weather Codes</a>
     */
    private String getWeatherDescription(Integer code) {
        if (code == null) return "未知";
        switch (code) {
            case 0: return "晴天";
            case 1: return "大部晴朗";
            case 2: return "多云";
            case 3: return "阴天";
            case 45: case 48: return "雾";
            case 51: return "小毛毛雨";
            case 53: return "毛毛雨";
            case 55: return "大毛毛雨";
            case 56: case 57: return "冻毛毛雨";
            case 61: return "小雨";
            case 63: return "中雨";
            case 65: return "大雨";
            case 66: case 67: return "冻雨";
            case 71: return "小雪";
            case 73: return "中雪";
            case 75: return "大雪";
            case 77: return "雪粒";
            case 80: return "阵雨";
            case 81: return "中阵雨";
            case 82: return "大阵雨";
            case 85: return "小阵雪";
            case 86: return "大阵雪";
            case 95: return "雷暴";
            case 96: case 99: return "雷暴伴冰雹";
            default: return "未知";
        }
    }

    /**
     * 根据天气代码返回对应emoji图标
     */
    private String getWeatherIcon(Integer code) {
        if (code == null) return "❓";
        switch (code) {
            case 0: return "☀️";
            case 1: return "🌤️";
            case 2: return "⛅";
            case 3: return "☁️";
            case 45: case 48: return "🌫️";
            case 51: case 53: case 55: return "🌦️";
            case 56: case 57: return "🌧️";
            case 61: case 63: case 65: return "🌧️";
            case 66: case 67: return "🌨️";
            case 71: case 73: case 75: case 77: return "❄️";
            case 80: case 81: case 82: return "🌧️";
            case 85: case 86: return "🌨️";
            case 95: case 96: case 99: return "⛈️";
            default: return "❓";
        }
    }
}