# Spring MVC 工具包（toolkit-webmvc）

> `yunjiao-source.tutorials4j.toolkit:toolkit-webmvc`：为 Servlet Web 应用自动装配全局异常处理器，并提供请求头、客户端 IP 与当前请求的静态工具。

## 模块简介

本模块面向 Spring MVC 的 Servlet Web 应用。引入后，`WebmvcToolkitAutoConfiguration` 在 Servlet Web 应用且容器存在 `io.micrometer.tracing.Tracer` 时，注册最高优先级的 `GlobalWebmvcExceptionHandler`，把静态资源未找到异常转换为 404 的 `ProblemDetail`。

模块同时提供两个静态工具接口：

- `HeaderUtils`：从 `HttpServletRequest`、`ServerHttpRequest`、`HttpInputMessage`、`HttpHeaders` 读取请求头、Cookie、Authorization、Bearer Token、Origin 等。
- `WebmvcUtils`：获取当前请求、解析客户端真实 IP、判断 IP 是否为私有或保留地址。

本模块不注册 `WebMvcConfigurer`、拦截器或过滤器，也不提供自定义配置项。工程内的 `assembly-resource-service-starter` 引入了本模块；`toolkit-sa-token` 以 optional 方式依赖本模块，用于复用 `HeaderUtils`。

## 核心功能

- 自动装配 Servlet 全局异常处理器：仅 `SERVLET` 类型 Web 应用生效，容器已有同类型 Bean 时退让。
- 静态资源 404 转换：处理 `org.springframework.web.servlet.resource.NoResourceFoundException`，返回 404、标题“客户端异常”、`detail` 为异常消息的 `ProblemDetail`。
- 错误详情统一通过 `HandleException` 生成：`errors` 属性中写入时间戳、错误码、traceId、异常类全限定名、字段错误与附加参数；4xx 不写堆栈并按 warn 记录日志，5xx 写入堆栈并按 error 记录日志。
- 复用 `HandleException` 的其他能力：`handleErrorCodeException` 返回 422，`handleException(t, status)` 可按调用方指定的状态码生成错误响应。
- 链路追踪：从 `Tracer.currentSpan()` 取 traceId；当前无 Span 时 traceId 为 `null`。
- 请求头工具：支持读取单个头、全部头值、判断头是否存在、读取 Cookie/Authorization/Origin/User-Agent，以及提取 Bearer Token。
- Web 工具：支持读取当前 `HttpServletRequest`、按代理请求头解析客户端 IP、判断站点本地/回环/链路本地/通配/组播地址。
- 不提供任何 `@ConfigurationProperties` 或 `@Value` 配置。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.webmvc.autoconfigure.WebmvcToolkitAutoConfiguration` | Servlet Web 自动配置，注册全局异常处理器 |
| `tutorials4j.toolkit.webmvc.component.GlobalWebmvcExceptionHandler` | `@RestControllerAdvice`，最高优先级，处理 `NoResourceFoundException` 并实现 `HandleException` |
| `tutorials4j.toolkit.webmvc.util.HeaderUtils` | 请求头静态工具接口，包含 Servlet 与 Spring `ServerHttpRequest` 两种请求抽象的重载 |
| `tutorials4j.toolkit.webmvc.util.WebmvcUtils` | 当前请求、客户端 IP 与私有/保留地址判断的静态工具接口 |
| `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 注册 `WebmvcToolkitAutoConfiguration` |
| `src/test/java/tutorials4j/toolkit/webmvc/**` | 自动配置测试与异常处理器单元测试，覆盖 Servlet/Reactive/非 Web 场景及 Bean 回退 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.webmvc.autoconfigure.WebmvcToolkitAutoConfiguration` | `@AutoConfiguration` 且 `@ConditionalOnWebApplication(type = Type.SERVLET)`；类本身无其他条件 | 声明 `globalWebmvcExceptionHandler(GlobalWebmvcExceptionHandler)`，方法上有 `@ConditionalOnMissingBean`，参数注入 `Tracer`；自动配置实例化时通过 `@PostConstruct` 输出 `[TOOLKIT-WEBMVC]` 开头的 trace 日志 |

该自动配置只有这一个 Bean 方法。`@ConditionalOnMissingBean` 以返回类型判断，业务侧只要声明了任意名称的 `GlobalWebmvcExceptionHandler` Bean，默认装配就会退让。`Tracer` 是 Bean 方法的必需参数：Servlet Web 应用缺少 `Tracer` Bean 时，启动会因依赖注入失败而报错（测试断言为 `UnsatisfiedDependencyException`）。容器中存在 `Tracer` 时，自动配置还会按 Bean 名称 `globalWebmvcExceptionHandler` 注册处理器，该名称在自动配置测试中被显式校验。

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中仅登记：

```text
tutorials4j.toolkit.webmvc.autoconfigure.WebmvcToolkitAutoConfiguration
```

该文件由模块 jar 携带，Spring Boot 读取后结合应用类型条件决定是否加载。

### 覆盖与关闭

- 覆盖：自行声明 `GlobalWebmvcExceptionHandler` Bean 即可让自动装配退让；也可直接实现自己的 `@RestControllerAdvice`。
- 关闭：本模块没有 `@ConditionalOnProperty`，只能通过 `spring.autoconfigure.exclude` 排除自动配置类：

```yaml
spring:
  autoconfigure:
    exclude: tutorials4j.toolkit.webmvc.autoconfigure.WebmvcToolkitAutoConfiguration
```

- 排除本模块自动配置不会移除 `Tracer` 依赖，因为 `toolkit-core` 的 `GlobalWebExceptionHandler` 同样通过构造器注入 `Tracer`。若应用完全不使用 Micrometer Tracing，需同时排除 `toolkit-core` 的 `ToolkitAutoConfiguration` 或提供 `Tracer` Bean。
- `GlobalWebmvcExceptionHandler` 使用 `@Order(Ordered.HIGHEST_PRECEDENCE)`，会先于默认顺序的 `@RestControllerAdvice` 匹配异常；`toolkit-core` 的 `GlobalWebExceptionHandler` 使用无参 `@Order`（最低优先级）作为兜底。与自定义 Advice 共存时需注意同一异常类型的匹配顺序。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value`，没有自带配置项，也没有配置元数据。它依赖以下 Spring Boot 标准配置（来源为 Spring Boot 本身，不是本模块定义的属性）：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.main.web-application-type` | `WebApplicationType` | 由 classpath 自动推断 | 决定应用是否按 Servlet Web 应用启动；只有 `SERVLET` 时本自动配置才生效 |
| `spring.autoconfigure.exclude` | `List<String>` | 空 | 可用于排除 `WebmvcToolkitAutoConfiguration` |

此外，`io.micrometer.tracing.Tracer` 是运行时必需的 Bean，通常由 Spring Boot 的 Micrometer Tracing 自动配置配合 tracing 桥接依赖提供；本模块不创建 `Tracer`，也没有相关自有属性。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-webmvc</artifactId>
    <version>${revision}</version>
</dependency>
```

本仓库当前 `revision` 为 `4.2.0-v1`。应用需同时是 Servlet Web 应用（例如引入 `spring-boot-starter-web`），并由 tracing 桥接或自定义 Bean 提供 `io.micrometer.tracing.Tracer`。

### 最简配置

无需编写 YAML。满足以下两个条件即自动装配：

1. 应用以 Servlet Web 应用运行；
2. 容器中已有 `Tracer` Bean。

自动配置后，访问不存在的静态资源会由 `GlobalWebmvcExceptionHandler` 返回 404 的 `ProblemDetail`。若业务侧已自定义 `GlobalWebmvcExceptionHandler`，则保持自定义 Bean 生效。其余未在本模块处理的异常（如业务异常、参数校验异常）继续由 `toolkit-core` 的 `GlobalWebExceptionHandler` 兜底。

## 依赖关系

| 依赖 | 说明 |
| --- | --- |
| `toolkit-core` | 提供 `HandleException`、`ErrorDetail`、`ErrorCategory`、`DefaultConsts` 等；其 `GlobalWebExceptionHandler` 与 `Tracer`、Servlet API、Commons Lang3 等依赖一并传递 |
| `spring-webmvc`（传递 `spring-web`） | 提供 `@RestControllerAdvice`、`NoResourceFoundException`、`ProblemDetail`、`ServerHttpRequest`、`HttpHeaders` 等 |
| `io.micrometer.tracing`（经 `toolkit-core` 传递） | 提供 `Tracer`/`Span`，本模块只消费而不创建，运行时需有对应 Bean |
| `assembly-resource-service-starter` | 工程内聚合启动器，已引入本模块 |
| `toolkit-sa-token`（optional） | 以可选依赖方式引用本模块的 `HeaderUtils` |

## 注意事项与扩展

- 本模块只专门处理 `NoResourceFoundException`；其余异常依赖 `toolkit-core` 的 `GlobalWebExceptionHandler`。该处理器的 `@ExceptionHandler` 覆盖 `ErrorCodeException`、`TooManyRequestException`、`UnauthorizedException`、`ConstraintViolationException`、`BindException` 与 `Exception`。
- 自动配置在容器已有 `GlobalWebmvcExceptionHandler` Bean 时退让，但不会检测自定义的其他 `@RestControllerAdvice`；如果自定义 Advice 需要接管同一异常类型，应声明同类型 `GlobalWebmvcExceptionHandler` Bean，或排除本自动配置。该处理器已是 `Ordered.HIGHEST_PRECEDENCE`，仅调整自定义 Advice 的 `@Order` 无法保证优先匹配。
- `HeaderUtils.getBearerToken` 只识别大小写敏感的 `Bearer ` 前缀；请求头缺失或前缀不匹配时返回 `null`，前缀后为空时返回空字符串。
- `HeaderUtils` 的类注释提到 Session ID、租户 ID，但当前源码未提供对应方法；实际可用方法以本文“核心功能”列出的请求头/Cookie/Authorization/Bearer Token/Origin/User-Agent 读取为主。
- `WebmvcUtils.getClientIp` 按 `X-Forwarded-For`、`X-Real-IP`、`Proxy-Client-IP`、`WL-Proxy-Client-IP`、`HTTP_CLIENT_IP`、`HTTP_X_FORWARDED_FOR` 的顺序取值，忽略空值与 `unknown`，多个地址取第一个，全部缺失时回退 `request.getRemoteAddr()`。它不校验请求是否来自可信代理，在不可信网络中直接依赖这些头存在伪造 IP 的风险。
- `WebmvcUtils.isPrivateOrReserved` 依赖 `InetAddress` 的站点本地、回环、链路本地、通配与组播判断；地址无法解析时返回 `false`。它不等同于完整的保留网段校验，传入主机名还可能触发 DNS 解析。
- 扩展方式：实现 `HandleException` 并以自定义 `@RestControllerAdvice` 复用统一的 `ProblemDetail` 构造逻辑；或自行声明 `GlobalWebmvcExceptionHandler` Bean 覆盖默认处理器。
- 本模块的测试使用 `ApplicationContextRunner`、`WebApplicationContextRunner`、`ReactiveWebApplicationContextRunner` 验证条件装配；将对应类日志级别调到 TRACE 后，可通过日志前缀 `[TOOLKIT-WEBMVC]` 确认自动配置是否加载。

## 相关文档

- [068-公共模块-Spring Boot 全局异常处理与参数校验实战（上）：架构设计与响应封装](../../docs/blog/068.md)
- [069-公共模块-Spring Boot 全局异常处理与参数校验实战（下）：校验异常精细化处理与 WebFlux 适配](../../docs/blog/069.md)
- [076-核心模块-构建优雅的Java异常处理框架：从错误码到全局异常处理](../../docs/blog/076.md)
