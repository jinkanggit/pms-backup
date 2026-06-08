package com.jinkang.blogservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MyInterceptorConfig implements WebMvcConfigurer {

    @Value("${upload.local.path:/tmp/personal-blog/uploadFile/}")
    private String uploadLocalPath;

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
