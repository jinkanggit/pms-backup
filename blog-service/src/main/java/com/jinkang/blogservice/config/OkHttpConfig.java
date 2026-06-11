package com.jinkang.blogservice.config;

import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * OkHttp配置类
 * 配置OkHttpClient实例，用于HTTP客户端请求
 * author: Jinking
 */
@Configuration
public class OkHttpConfig {

    /**
     * 创建OkHttpClient实例
     * 配置连接超时、读取超时、写入超时等参数
     *
     * @return OkHttpClient实例
     */
    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)       // 连接超时时间
                .readTimeout(5, TimeUnit.SECONDS)          // 读取超时时间
                .writeTimeout(5, TimeUnit.SECONDS)         // 写入超时时间
                .connectionPool(new ConnectionPool(        // 连接池配置
                        32,                               // 最大空闲连接数
                        60,                               // 连接存活时间
                        TimeUnit.SECONDS
                ))
                .followRedirects(true)                     // 跟随重定向
                .followSslRedirects(true)                  // 跟随SSL重定向
                .retryOnConnectionFailure(false)           // 连接失败不重试
                .build();
    }
}
