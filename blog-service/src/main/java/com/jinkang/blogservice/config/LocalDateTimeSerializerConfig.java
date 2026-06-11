package com.jinkang.blogservice.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * LocalDateTime序列化配置类
 * 配置Jackson对LocalDateTime类型的序列化和反序列化规则
 * author: Jinking
 */
@Configuration
public class LocalDateTimeSerializerConfig {

    /**
     * 配置Jackson的LocalDateTime序列化和反序列化
     *
     * @return Jackson配置定制器
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            // 序列化：将LocalDateTime转换为"yyyy-MM-dd HH:mm:ss"格式字符串
            builder.serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            // 反序列化：支持多种格式的时间字符串解析
            builder.deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer());
        };
    }

    /**
     * LocalDateTime反序列化器
     * 支持三种格式：时间戳、"yyyy-MM-dd HH:mm:ss"格式字符串、ISO_LOCAL_DATE_TIME格式
     */
    public static class LocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {
        @Override
        public LocalDateTime deserialize(JsonParser p, DeserializationContext deserializationContext)
                throws IOException {
            String text = p.getText();
            if (text == null || text.isEmpty()) {
                return null;
            }
            try {
                // 尝试解析为时间戳（毫秒）
                long timestamp = Long.parseLong(text);
                if (timestamp > 0) {
                    return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
                }
                return null;
            } catch (NumberFormatException e) {
                try {
                    // 尝试解析为"yyyy-MM-dd HH:mm:ss"格式
                    return LocalDateTime.parse(text, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } catch (Exception e2) {
                    // 尝试解析为ISO标准格式
                    return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
            }
        }
    }

}
