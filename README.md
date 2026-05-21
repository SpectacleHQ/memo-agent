# memo-agent

`memo-agent` 是一个基于 Java 25、Spring Boot 4、Spring Cloud 2025 和 Gradle Kotlin DSL 的多模块微服务示例工程。

## 模块

- `memo-common`：公共基础模块，放置通用常量、DTO、工具类等共享代码。
- `memo-gateway`：Spring Cloud Gateway WebFlux 网关服务，通过 Nacos 服务发现转发请求。
- `memo-user-service`：用户服务，集成 Spring MVC、Spring Data JDBC、Redis、Flyway、Nacos 注册与配置。

## 环境要求

- JDK 25
- Docker / Docker Compose
- Git

## 本地基础设施

启动 PostgreSQL、Redis、Nacos：

```powershell
docker compose up -d postgres redis nacos
```

Nacos 控制台：

```text
http://127.0.0.1:18080
```

## 环境变量

复制 `.env.example` 为 `.env.dev`，并按本地 Nacos 用户和命名空间调整：

```powershell
Copy-Item .env.example .env.dev
```

IntelliJ IDEA 运行配置中需要加载这些变量，或在终端中手动设置对应环境变量。

## Nacos 配置

当前服务使用 `dev` 分组，命名空间由 `NACOS_NAMESPACE` 指定。配置内容建议使用 YAML 格式。

### memo-gateway

网关本地配置会导入：

```yaml
spring:
  config:
    import:
      - nacos:memo-gateway?group=${ENV}
```

用户服务路由示例：

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: memo-user-service
              uri: lb://memo-user-service
              predicates:
                - Path=/api/users/**
              filters:
                - StripPrefix=2
```

### memo-user-service

用户服务本地配置会导入：

```yaml
spring:
  config:
    import:
      - nacos:memo-user-service?group=dev
```

示例配置包括 `server.port`、PostgreSQL、Redis、连接池、虚拟线程和 OTLP 指标开关。

## 启动服务

编译全部模块：

```powershell
.\gradlew.bat -g .gradle-user-home :classes
```

启动网关：

```powershell
.\gradlew.bat -g .gradle-user-home :memo-gateway:bootRun
```

启动用户服务：

```powershell
.\gradlew.bat -g .gradle-user-home :memo-user-service:bootRun
```

默认端口：

- `memo-gateway`：由本地或 Nacos 配置决定，当前开发约定为 `8080`
- `memo-user-service`：当前开发约定为 `8081`

## 常见问题

### IntelliJ IDEA 提示命令行过长

在运行配置中把 `Shorten command line` 设置为 `argfile`、`classpath file` 或 `JAR manifest`。

### Nacos YAML 配置没有生效

确认 Nacos 配置格式为 `YAML`，并在客户端配置中声明：

```yaml
spring:
  cloud:
    nacos:
      config:
        file-extension: yaml
```

### OTLP 指标上报连接 localhost:4318 失败

本地未启动 OpenTelemetry Collector 或 Jaeger 时，可以关闭 OTLP metrics export：

```yaml
management:
  otlp:
    metrics:
      export:
        enabled: false
```
