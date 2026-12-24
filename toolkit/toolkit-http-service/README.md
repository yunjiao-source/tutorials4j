# 工具箱 HTTP 服务客户端模块（toolkit-http-service）

> `yunjiao-source.tutorials4j.toolkit:toolkit-http-service`：为 Spring HTTP Service（`RestClient` 代理）分组统一追加 Sa-Token 服务间令牌与登录账号请求头的自动配置模块。

## 模块简介

toolkit-http-service 解决服务间 HTTP 调用的上下文透传问题：当应用使用 Spring Framework 的 HTTP Service 客户端（`@HttpExchange` 接口，通过 `@ImportHttpServices` 注册）发起调用时，自动在出站请求头中写入 Sa-Token 服务间调用令牌和当前登录账号。

模块依赖 toolkit-aop 与 toolkit-sa-token：前者提供 AOP 相关依赖，后者提供 Sa-Token 集成；自身只包含一个自动配置类和一个请求拦截器，没有配置属性。工程中 `feature-basic-api`、`feature-upms-api`、`feature-oss-api` 等 API 模块依赖它，并各自通过 `@ImportHttpServices` 导入自己的 `@HttpExchange` 客户端。

该模块自动配置只对 Servlet Web 应用生效。它不针对 OpenFeign 的 `RequestInterceptor`，作用对象是 `RestClientHttpServiceGroupConfigurer` 所管理的 HTTP Service 客户端。

## 核心功能

- `ServiceHttpToolkitAutoConfiguration` 在 Servlet Web 应用下注册一个 `RestClientHttpServiceGroupConfigurer` Bean，对每个 HTTP Service 分组中的客户端统一追加拦截器。
- 配置器通过 `groups.forEachClient((group, builder) -> builder.requestInterceptor(interceptor))` 为分组内所有客户端添加同一个 `HeaderAppendClientHttpRequestInterceptor` 实例。
- 拦截器在每次出站请求前设置 `SaSameUtil.SAME_TOKEN` 请求头，值为 `SaSameUtil.getToken()`，用于 Sa-Token 服务间调用令牌透传。
- 拦截器同时设置 `X-Login-Id` 请求头（常量 `DefaultConsts.HTTP_HEADER_LOGIN_ID`），值为 `SecurityUtils.getAccount()`，即当前 Spring Security 认证的 `Authentication.getName()`。
- 拦截器无状态，所有客户端共享同一实例；每次调用时读取当前线程的 `SecurityContextHolder` 内容。
- 自动配置没有 `@ConditionalOnClass`、`@ConditionalOnProperty` 等额外条件，只以 Servlet Web 应用作为条件。
- 模块依赖 `spring-cloud-starter-loadbalancer`，为 Spring Cloud 环境下的客户端负载均衡能力提供依赖（源码本身未直接调用 LoadBalancer API）。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `autoconfigure.ServiceHttpToolkitAutoConfiguration` | 注册 HTTP Service 分组配置器；条件为 Servlet Web 应用 |
| `support.HeaderAppendClientHttpRequestInterceptor` | 出站请求头拦截器，写入 Sa-Token 令牌与登录账号 |
| `tutorials4j.toolkit.core.constant.DefaultConsts` | 提供 `X-Login-Id` 常量（来自 toolkit-core） |
| `tutorials4j.toolkit.core.util.SecurityUtils` | 读取当前登录账号（来自 toolkit-core） |
| `cn.dev33.satoken.same.SaSameUtil` | 获取 Sa-Token 服务间调用令牌（第三方） |
| `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 自动配置注册文件 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.http.service.autoconfigure.ServiceHttpToolkitAutoConfiguration` | `@ConditionalOnWebApplication(type = Type.SERVLET)`；没有 `@ConditionalOnClass`、`@ConditionalOnProperty` | 注册 `RestClientHttpServiceGroupConfigurer`，为每个 HTTP Service 分组的客户端追加 `HeaderAppendClientHttpRequestInterceptor` |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册了 `tutorials4j.toolkit.http.service.autoconfigure.ServiceHttpToolkitAutoConfiguration`。

### 覆盖与关闭

本模块没有 `@ConditionalOnMissingBean`，也没有 `enabled` 开关。自定义同类型的 `RestClientHttpServiceGroupConfigurer` 不会让默认配置器退让；若要替换或关闭该行为，应排除自动配置后自行装配：

```yaml
spring:
  autoconfigure:
    exclude: tutorials4j.toolkit.http.service.autoconfigure.ServiceHttpToolkitAutoConfiguration
```

只有在 Servlet Web 应用条件下才会创建该配置器；Reactive Web 应用、非 Web 应用不会生效。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value`，没有自有配置项。拦截器写入的请求头名称与取值来源固定：

- 服务间令牌头：`SaSameUtil.SAME_TOKEN`，值由 Sa-Token 的 `SaSameUtil.getToken()` 提供（来源：Sa-Token）。
- 登录账号头：`X-Login-Id`，值由 `SecurityUtils.getAccount()` 提供（来源：toolkit-core）。

Sa-Token 自身的配置属于第三方标准配置，由 Sa-Token 负责；本模块不新增、不重命名任何配置键。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-http-service</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

本模块不需要任何 YAML 配置。使用前提是：

1. 应用为 Servlet Web 应用（例如引入 `spring-boot-starter-web` 或 Spring MVC 依赖）。
2. 业务侧通过 `@ImportHttpServices(group = "...", types = ...)` 导入使用 `@HttpExchange` 声明的 HTTP Service 客户端。
3. 应用具备 Spring Security 上下文时，`X-Login-Id` 才能取到认证账号；没有认证时 `SecurityUtils.getAccount()` 为 `null`，拦截器源码未做判空，仍会执行 `headers.set(...)`。

客户端分组注册后，本模块的 `RestClientHttpServiceGroupConfigurer` 会自动为每个客户端挂上拦截器，无需为单个客户端重复添加。

## 依赖关系

- 本工程模块：`toolkit-aop`（聚合 AOP/AspectJ 与 Resilience4j 依赖）、`toolkit-sa-token`（Sa-Token 集成，并传递 `toolkit-core`、可选的 `toolkit-webmvc`）。
- 关键第三方库：`org.springframework.cloud:spring-cloud-starter-loadbalancer`、Sa-Token（`sa-token-core`，由 toolkit-sa-token 传递）。
- 作用对象：Spring Framework 的 `org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer` 与 `ClientHttpRequestInterceptor`。

## 注意事项与扩展

- 自动配置要求 Servlet Web 应用，因此只使用 `RestClient`、没有 Servlet 容器的非 Web 服务，或使用 WebFlux 的响应式服务，都不会装配该拦截器。
- 本模块作用于 Spring HTTP Service 客户端，不是 OpenFeign。若工程使用 OpenFeign，需要在 Feign 侧通过自身拦截器实现同等请求头透传。
- 拦截器对每个出站请求执行 `headers.set(...)`，会覆盖请求上已有的同名请求头；它也不判断账号是否为空。
- `X-Login-Id` 的值是认证名称（用户名），不是用户 ID；获取用户 ID 需在业务侧另行扩展。
- 拦截器是共享实例，源码中没有可变状态，线程安全性依赖于每次请求读取 `SecurityContextHolder` 与 Sa-Token 静态方法；异步线程、未经过安全过滤链的调用可能无法获得登录上下文。
- 若要增加额外请求头，可自行实现 `ClientHttpRequestInterceptor` 或另注册一个 `RestClientHttpServiceGroupConfigurer`（需注意执行顺序）；若要替换本模块的拦截器，则需排除自动配置后自行注册配置器。
- 引入本模块会传递 toolkit-core，其自动配置 `ToolkitAutoConfiguration` 需要 `Tracer` Bean；仅使用 HTTP 客户端时也要注意该依赖条件。

## 相关文档

以下文章讨论工程内 HTTP 客户端拦截器、默认请求头与链路追踪头的设计，与本模块的请求头透传思路相关：

- [015-web模块-基于Spring Boot的HTTP客户端日志与默认配置实战](../../docs/blog/015.md)
- [016-web模块-基于 MDC 的分布式追踪框架设计与实现](../../docs/blog/016.md)
