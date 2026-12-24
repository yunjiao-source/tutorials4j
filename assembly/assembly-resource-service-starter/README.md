# 资源微服务启动器

> 聚合 WebMVC、Sa-Token、缓存、OpenAPI、可观测性、Nacos 与 OpenFeign 的资源微服务启动器（`assembly-resource-service-starter`）。

## 模块简介

本模块是一个纯聚合型 Starter，没有自有 Java 源码、资源文件或自动配置类。它把资源类微服务常用的能力一次性聚合到依赖树中：Servlet Web、Sa-Token 认证、Caffeine/Redis 缓存、OpenAPI 文档、Actuator/Prometheus/Brave 链路追踪、Nacos 注册与配置中心、OpenFeign。

模块位于 `assembly` 聚合下，被 `service-uaa`、`service-system`、`service-oss`、`service-test`、`service-ai`、`service-ai-rag`、`service-ai-mcp` 等服务直接依赖。这些服务可以在此基础上额外补充自己的业务 Feature、数据访问与服务间调用依赖。

适用场景：需要快速搭建具备统一认证、缓存、文档与可观测能力的 Spring Boot 4 资源服务；需要 Nacos 服务发现与配置管理；需要 OpenFeign 调用其他微服务。需要消息总线的服务还需另行引入 `assembly-bus-amqp-starter`。

## 核心功能

- 提供 Servlet Web 运行基础（`spring-boot-starter-web`）。
- 接入 Sa-Token：`sa-token-spring-boot4-starter`、`sa-token-redis-template` 与 `toolkit-sa-token`，具备过滤器、拦截器、权限缓存及 Redis 会话存储能力。
- 接入 `toolkit-springdoc`，自动注册统一的 OpenAPI 元信息 Bean。
- 接入 `toolkit-webmvc`，启用 Servlet 全局异常处理及 Web 工具类。
- 接入 `toolkit-cache-caffeine` 与 `toolkit-cache-redis`，可按 `tutorials4j.toolkit.cache.type` 选择 Caffeine 本地缓存或 Redis 分布式缓存，并提供 Redis 分布式锁。
- 接入 Actuator、Prometheus 与 Brave 链路追踪（`spring-boot-micrometer-tracing-brave`、`micrometer-tracing-bridge-brave`）。
- 接入 Nacos 服务发现与配置中心，并引入 `spring-cloud-starter-openfeign` 启动器（当前 `feature-*-api` 的远程客户端基于 Spring HTTP Interface，OpenFeign 作为可用能力保留）。
- 通过 `commons-pool2` 为 Redis 连接池提供依赖支持。

## 核心类与目录

本模块没有 Java 源码与 `META-INF/spring/...AutoConfiguration.imports`，能力由下列依赖聚合而来。

| 依赖 | 作用 |
| --- | --- |
| `toolkit-core` | 公共常量、模型、异常、上下文与指标选项 |
| `toolkit-springdoc` | 默认 `OpenAPI` 文档 Bean |
| `toolkit-webmvc` | Servlet Web 全局异常处理与 Header/WebMvc 工具 |
| `toolkit-sa-token` | Sa-Token 过滤器、拦截器、策略与异常桥接 |
| `toolkit-cache-caffeine` | Caffeine 命名缓存管理器 |
| `toolkit-cache-redis` | Redis 命名缓存、模板装饰器与分布式锁 |
| `sa-token-spring-boot4-starter` | Sa-Token 与 Spring Boot 4 的启动器集成 |
| `sa-token-redis-template` | Sa-Token 的 Redis 模板存储适配 |
| `commons-pool2` | Redis 连接池实现依赖 |
| `spring-boot-starter-web` | Servlet Web / Spring MVC 基础 |
| `spring-boot-starter-actuator` | 健康检查与运维端点 |
| `micrometer-registry-prometheus` | Prometheus 指标导出 |
| `spring-boot-micrometer-tracing-brave` | Spring Boot 4 的 Brave 追踪集成 |
| `micrometer-tracing-bridge-brave` | Micrometer Tracing 到 Brave 的桥接 |
| `spring-cloud-starter-alibaba-nacos-discovery` | Nacos 服务注册与发现 |
| `spring-cloud-starter-alibaba-nacos-config` | Nacos 配置中心 |
| `spring-cloud-starter-openfeign` | OpenFeign 客户端 |

## 自动配置

### 自动配置类

本模块没有自有自动配置类。引入后，下列依赖模块的自动配置会通过各自 jar 内的 `META-INF/spring/...AutoConfiguration.imports` 生效；此外还有 Nacos、OpenFeign、Actuator、Brave、Sa-Token 等第三方启动器自带的自动配置。

| 依赖模块 | 带来的自动配置 |
| --- | --- |
| `toolkit-webmvc` | `WebmvcToolkitAutoConfiguration` |
| `toolkit-sa-token` | `SaTokenSecurityToolkitAutoConfiguration`、`WebmvcSaTokenSecurityToolkitAutoConfiguration`、`ReactorSaTokenSecurityToolkitAutoConfiguration` |
| `toolkit-springdoc` | `SpringdocToolkitAutoConfiguration` |
| `toolkit-cache-caffeine` | `CaffeineCacheToolkitAutoConfiguration` |
| `toolkit-cache-redis` | `RedisCacheToolkitAutoConfiguration` |
| 第三方启动器 | Nacos 注册/配置、OpenFeign、Actuator、Brave 追踪、Sa-Token 等各自的标准自动配置 |

### 自动配置注册

本模块目录下没有 `src/main/resources`，因此不存在自有 imports 清单。所有自动配置均来自传递依赖的 jar；其中 `toolkit-sa-token` 的 Servlet 配置仅在 Servlet Web 应用且类路径存在 `SaServletFilter` 时生效，响应式配置仅在 Reactive 应用且存在 `SaReactorFilter` 时生效。

### 覆盖与关闭

- 本模块无自有开关；无法通过该模块直接关闭某个依赖，只能在具体工程中用 `spring.autoconfigure.exclude` 排除对应自动配置类，例如 `tutorials4j.toolkit.satoken.autoconfigure.SaTokenSecurityToolkitAutoConfiguration`。
- Sa-Token 过滤策略由 `tutorials4j.toolkit.security.sa-token.filter.*` 控制；指标由各 toolkit 模块自身的 `*.metrics.enabled` 控制；Springdoc 端点由 `springdoc.api-docs.enabled`、`springdoc.swagger-ui.enabled` 控制。
- Nacos 可通过 Spring Cloud Alibaba 的标准属性分别控制注册发现与配置中心；禁用后相应能力不可用。
- 可以通过自定义同类型 Bean 覆盖 `toolkit-springdoc` 的 `OpenAPI` 与 `toolkit-webmvc` 的 `GlobalWebmvcExceptionHandler` 等带 `@ConditionalOnMissingBean` 的 Bean；没有该条件的 Bean 需排除自动配置后自行声明。

## 配置项

本模块无自有 `@ConfigurationProperties`。以下为聚合组件在仓库示例中使用的标准配置；默认值以各依赖组件为准，本模块不做覆盖。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.application.name` | `String` | 无（建议必填） | 应用名，用于 Nacos 服务名与 Springdoc 描述 |
| `spring.cloud.nacos.discovery.server-addr` | `String` | 组件默认 | Nacos 注册中心地址；仓库示例为 `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` |
| `spring.cloud.nacos.discovery.namespace` | `String` | 组件默认 | Nacos 命名空间；仓库示例为 `${TUTORIALS4J_NACOS_NAMESPACE:public}` |
| `spring.cloud.nacos.discovery.group` | `String` | 组件默认 | 注册分组；仓库示例为 `DEFAULT_GROUP` |
| `spring.cloud.nacos.discovery.username` / `password` | `String` | 组件默认 | Nacos 认证账号，仓库示例由环境变量提供 |
| `spring.config.import` | `List<String>` | 无 | Nacos 配置导入，如 `optional:nacos:base.yaml?group=common` |
| `sa-token.token-name` | `String` | 组件默认 | Sa-Token Token 与 Cookie 名称；仓库示例为 `satoken` |
| `sa-token.is-log` | `boolean` | 组件默认 | Sa-Token 操作日志；仓库示例为 `true` |
| `tutorials4j.toolkit.security.sa-token.filter.*` | 见 Sa-Token 模块 | 空列表等 | 过滤器、拦截器、权限缓存配置 |
| `tutorials4j.toolkit.cache.type` | `CacheType` | `redis` | 缓存实现类型，可选 `caffeine` 或 `redis` |
| `springdoc.api-docs.enabled` / `springdoc.swagger-ui.enabled` | `boolean` | 组件默认 | 控制 OpenAPI 文档与 Swagger UI |
| `management.endpoints.web.exposure.include` | `List<String>` | 组件默认 | Actuator 暴露端点；仓库示例为 `health,info,prometheus,metrics` |

Sa-Token 工具包自身的完整配置项见 [`toolkit-sa-token`](../../toolkit/toolkit-sa-token/README.md)。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.assembly</groupId>
    <artifactId>assembly-resource-service-starter</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
spring:
  application:
    name: service-demo
  config:
    import:
      - optional:nacos:base.yaml?group=common
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}

sa-token:
  token-name: satoken
  is-log: true

tutorials4j:
  toolkit:
    security:
      sa-token:
        filter:
          auth-strategies:
            - logging
            - checkLogin
        interceptor:
          handle-annotation: true
```

需要消息总线时，再引入 `assembly-bus-amqp-starter` 并配置 `spring.cloud.bus.base-packages` 与 RabbitMQ。

## 依赖关系

- 工程内模块：`toolkit-core`、`toolkit-springdoc`、`toolkit-webmvc`、`toolkit-sa-token`、`toolkit-cache-caffeine`、`toolkit-cache-redis`。
- 第三方库：Sa-Token 启动器与 Redis 模板、Spring Boot Web/Actuator、Micrometer Prometheus、Brave Tracing、Spring Cloud Alibaba Nacos Discovery/Config、Spring Cloud OpenFeign、commons-pool2。
- 版本由根 POM 的 Spring Boot 4.2、Spring Cloud、Spring Cloud Alibaba 依赖管理统一控制。

## 注意事项与扩展

- 本模块不包含数据访问（JPA/MyBatis-Plus）、消息队列、Nacos 配置内容本身；数据库、JPA、Redis 等配置需通过 Nacos 或其他方式提供。
- 本模块不包含 Spring Cloud Bus；需要广播远程事件的服务需额外引入 `assembly-bus-amqp-starter`（仓库中的 `service-uaa`、`service-system`、`service-test` 即如此）。
- `toolkit-sa-token` 的策略列表默认为空，虽引入本启动器仍需显式配置 `auth-strategies` 等，否则过滤器不会执行登录校验。
- Sa-Token 的 Redis 存储依赖 `spring.data.redis.*` 连接；Redis 不可用会影响登录会话与权限缓存。
- 生产环境应通过 `management.endpoints.web.exposure.include` 与 `management.endpoint.health.show-details` 收紧 Actuator 暴露范围。
- 资源服务通常还会按需加入数据/消息等 Feature 模块；本启动器只负责横切能力聚合。

## 相关文档

暂无
