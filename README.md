# Personal Multi Blog - 后端服务

## 项目简介

个人博客管理系统的后端服务，基于 Spring Boot 2.6 + JPA + Shiro 构建，提供用户认证、文章管理、RSS订阅、笔记管理、图库管理、AI聊天、数据库备份等核心功能。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 1.8 | JDK 8 |
| Spring Boot | 2.6.13 | 基础框架 |
| Spring Data JPA | 2.6.x | ORM 框架 |
| Apache Shiro | 1.4.0 | 认证授权 |
| MySQL | 8.x | 数据库 |
| Swagger | 3.0.0 | API 文档 |
| Hutool | 5.7.16 | 工具库 |
| OkHttp | 4.9.3 | HTTP 客户端 |
| Rome | 1.18.0 | RSS 解析 |
| Jsoup | 1.15.4 | HTML 解析 |
| POI | 5.2.3 | Excel 导出 |
| 七牛云 SDK | 7.15.1 | 对象存储 |
| 阿里云 OSS SDK | 3.17.1 | 对象存储（oss-service 模块） |

## 项目结构

```
personal-backend/
├── pom.xml                    # 父 POM
├── blog-service/              # 主服务模块
│   ├── pom.xml
│   ├── Dockerfile
│   ├── sql/init.sql           # 数据库初始化脚本
│   └── src/main/resources/
│       ├── application.yml    # 主配置文件
│       └── logback-spring-dev.xml
└── oss-service/               # OSS 文件服务模块
    └── pom.xml
```

## 快速开始

### 环境要求

- JDK 8（必须，不支持更高版本）
- Maven 3.6+
- MySQL 8.x

> **注意**：本项目不依赖 Redis。Session 使用 Shiro 的 MemorySessionDAO 存储在内存中。

### 1. 配置数据库

修改 `blog-service/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_blog?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8
    username: root
    password: your_password
```

### 2. 初始化数据库

```bash
mysql -u root -p < blog-service/sql/init.sql
```

该脚本会创建数据库、表结构，并插入默认管理员用户。

### 3. 配置 OSS（可选）

如需使用文件上传功能，需在 `application.yml` 中配置 OSS 凭证：

```yaml
# 阿里云 OSS
aliyun:
  oss:
    endpoint: https://oss-cn-chengdu.aliyuncs.com
    accessKeyId: your-access-key-id
    accessKeySecret: your-access-key-secret
    bucketName: your-bucket-name

# 七牛云 OSS
oss:
  qiniu:
    accessKey: your-access-key
    secretKey: your-secret-key
    bucket: your-bucket-name
    domain: https://your-domain.com
```

> 不配置 OSS 时，文件将上传到本地 `/tmp/personal-blog/uploadFile/` 目录。

### 4. 启动服务

```bash
# 方式一：Maven 启动（开发）
cd blog-service
mvn spring-boot:run

# 方式二：打包后启动
mvn clean package -DskipTests
java -jar blog-service/target/blog-service-1.0-SNAPSHOT.jar
```

服务启动在 `http://localhost:8080/blog`

### 5. 默认用户

| 字段 | 值 |
|------|-----|
| 用户名 | admin |
| 密码 | admin123 |

> 首次登录后，密码会自动从 MD5 升级为 BCrypt 加密存储。

## API 文档

启动后访问 Swagger UI：`http://localhost:8080/blog/swagger-ui/index.html`

## 认证机制

- 基于 Shiro + 自定义 Token 认证
- Token 通过 `Authorization: Bearer <token>` 请求头传递
- Session 超时时间：30 分钟
- Session 存储在内存中（MemorySessionDAO），**服务重启后 Session 失效**，前端会自动跳转登录页

### 密码策略

系统支持两种密码格式，并自动迁移：

| 格式 | 特征 | 说明 |
|------|------|------|
| BCrypt | 以 `$2a$` 或 `$2b$` 开头 | 新用户和修改密码后使用 |
| MD5（旧） | 32位十六进制字符串 | 历史遗留，登录成功后自动升级为 BCrypt |

## Docker 部署

### 构建镜像

```bash
cd blog-service
mvn clean package -DskipTests
docker build -t pms-backend:latest .
```

### 运行容器

```bash
docker run -d \
  --name pms-backend \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/personal_blog?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8 \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=your_password \
  pms-backend:latest
```

## 生产环境部署注意事项

### Nginx 反向代理

所有 SSE（Server-Sent Events）接口必须禁用缓冲，否则流式输出会变成一次性返回：

```nginx
# AI 聊天 SSE 流
location /blog/api/ai/chat/stream {
    proxy_pass http://backend;
    proxy_buffering off;
    proxy_cache off;
    proxy_set_header Connection '';
    proxy_http_version 1.1;
    chunked_transfer_encoding off;
}

# 数据库备份进度 SSE 流
location /blog/database/backup/stream {
    proxy_pass http://backend;
    proxy_buffering off;
    proxy_cache off;
    proxy_set_header Connection '';
    proxy_http_version 1.1;
    chunked_transfer_encoding off;
}

# 其他 API 请求
location /blog/ {
    proxy_pass http://backend;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
}
```

### 文件上传限制

默认最大 10MB，如需调整可在 `application.yml` 中修改：

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

### Session 持久化（建议）

当前 Session 存储在内存中，重启即丢失。生产环境建议接入 Redis 存储 Session，避免用户因服务重启被强制登出。

### 敏感配置

生产环境请通过环境变量覆盖以下配置，避免明文存储在配置文件中：

- 数据库用户名/密码
- OSS AccessKey/SecretKey
- 邮件服务密码
