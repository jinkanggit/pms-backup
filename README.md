# Personal Multi Blog - 后端服务

## 项目简介

个人博客系统的后端服务模块，提供用户管理、文章管理、标签分类等核心功能。

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.x
- Redis

### 配置文件

修改 `blog-service/src/main/resources/application.yml` 中的数据库和Redis配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_blog
    username: root
    password: your_password
  redis:
    host: 127.0.0.1
    port: 6379
```

### 初始化数据库

执行 `blog-service/sql/init.sql` 初始化数据库结构和默认数据。

### 默认用户信息

| 字段 | 值 |
|------|-----|
| 用户名 | admin |
| 密码 | admin123 |
| 密码MD5(大写) | 0192023A7BBD73250516F069DF18B500 |
| 邮箱 | admin@example.com |
| 昵称 | 管理员 |

### 启动服务

```bash
mvn spring-boot:run
```

服务将在 `http://localhost:8080/blog` 启动

### API 文档

访问 `http://localhost:8080/blog/swagger-ui/index.html` 查看完整的 API 文档

## 部署注意事项

### Nginx 反向代理与 SSE 流式输出

AI 聊天功能使用 SSE（Server-Sent Events）实现流式输出。生产环境部署时，如果使用 Nginx 反向代理，**必须禁用 SSE 响应的缓冲**，否则流式输出会变成一次性返回。

在 Nginx 配置中为 SSE 接口添加 `proxy_buffering off;`：

```nginx
location /blog/api/ai/chat/stream {
    proxy_pass http://backend;
    proxy_buffering off;
    proxy_cache off;
    proxy_set_header Connection '';
    proxy_http_version 1.1;
    chunked_transfer_encoding off;
}
```

## 已知问题

### MD5 密码加密大小写问题

**问题描述**:
- 系统使用 MD5 加密用户密码，Java 端输出大写，MySQL 输出小写
- 大小写不一致会导致登录验证失败

**解决方式**:
- 通过系统注册功能创建的用户不受影响
- 手动插入测试用户时，请使用大写 MD5 值
- 例如：密码 "123456" 对应的 MD5 为 `E10ADC3949BA59ABBE56E057F20F883E`

详见主项目文档：[PROJECT_README.md](../PROJECT_README.md)