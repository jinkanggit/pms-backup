package com.jinkang.blogservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC拦截器配置类
 * 配置资源处理器，映射上传文件的访问路径
 * author: Jinking
 */
@Configuration
public class MyInterceptorConfig implements WebMvcConfigurer {

    /**
     * 本地文件上传路径（从配置文件读取）
     */
    @Value("${upload.local.path:/tmp/personal-blog/uploadFile/}")
    private String uploadLocalPath;

    /**
     * 配置资源处理器，映射上传文件的访问路径
     * 支持两种URL格式：
     * 1. 完整路径: /blog/uploadFile/xxx
     * 2. 相对路径: uploadFile/xxx
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 文章上传资源映射（兼容绝对URL: /blog/blog/uploadFile/articles/xxx.jpg）
        registry.addResourceHandler("blog/uploadFile/articles/**")
                .addResourceLocations("file:" + uploadLocalPath + "articles/");
        registry.addResourceHandler("blog/uploadFile/login/**")
                .addResourceLocations("file:" + uploadLocalPath + "login/");
        registry.addResourceHandler("blog/uploadFile/avatar/**")
                .addResourceLocations("file:" + uploadLocalPath + "avatar/");
        // 兼容相对URL: /blog/uploadFile/xxx.jpg（context-path剥离后的路径）
        registry.addResourceHandler("uploadFile/articles/**")
                .addResourceLocations("file:" + uploadLocalPath + "articles/");
        registry.addResourceHandler("uploadFile/login/**")
                .addResourceLocations("file:" + uploadLocalPath + "login/");
        registry.addResourceHandler("uploadFile/avatar/**")
                .addResourceLocations("file:" + uploadLocalPath + "avatar/");
    }
}
