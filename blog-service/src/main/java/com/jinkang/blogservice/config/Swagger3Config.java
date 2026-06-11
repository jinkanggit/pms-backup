package com.jinkang.blogservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.oas.annotations.EnableOpenApi;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Swagger3配置类
 * 配置API文档生成器，用于生成OpenAPI 3.0规格的接口文档
 * author: jinking
 * create: 2024-01-08
 */
@Configuration
@EnableOpenApi
public class Swagger3Config {

    /**
     * 创建Swagger文档配置
     *
     * @return Docket实例，用于配置API文档
     */
    @Bean
    public Docket docket(){
        return new Docket(DocumentationType.OAS_30)
                .apiInfo(apiInfo())           // 设置API信息
                .enable(true)                 // 启用Swagger
                .select()
                // 设置接口扫描范围，指向controller包
                .apis(RequestHandlerSelectors.basePackage("com.jinkang.blogservice.controller"))
                .paths(PathSelectors.any())   // 匹配所有路径
                .build();
    }

    /**
     * 构建API信息
     *
     * @return ApiInfo实例，包含文档标题、描述、联系方式等信息
     */
    private ApiInfo apiInfo(){
        return new ApiInfoBuilder()
                .title("个人博客系统接口文档")              // 文档标题
                .description("个人博客系统")                 // 文档描述
                .contact(new Contact("码上言", "https://xyhwh.gitee.io/blog/", "作者Email"))  // 联系人信息
                .version("1.0")                             // API版本号
                .build();
    }

}

