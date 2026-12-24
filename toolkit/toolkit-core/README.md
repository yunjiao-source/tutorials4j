# 工具箱核心模块（toolkit-core）

> `yunjiao-source.tutorials4j.toolkit:toolkit-core`：提供线程池、统一异常与错误码、全局 Web 异常处理、SpEL 方法表达式、雪花 ID、安全上下文与资源访问等通用基础设施。

## 模块简介

toolkit-core 是 toolkit 的能力底座，不包含业务逻辑，集中沉淀各子模块及业务服务都会用到的 Java 基础设施：线程池封装、异常与错误码模型、`ProblemDetail` 全局异常处理、SpEL 求值器、Snowflake ID、Spring Security 上下文读取、Spring 容器与资源访问工具，以及通用函数接口和基础模型。

在工程中，它位于最底层。toolkit-json、toolkit-ip2region、toolkit-p6spy、toolkit-webmvc、toolkit-webflux、toolkit-aop 都直接依赖它；toolkit-http-service 等模块则经由 toolkit-aop、toolkit-sa-token 间接使用。核心自动配置在加入 classpath 后自动生效，业务侧无需在启动类上添加 `@Import`。

适用场景包括：需要统一业务异常与 HTTP 错误响应、需要管理全局线程池、需要通过 SpEL 解析方法参数、需要生成雪花 ID，或在非 Web 场景下直接使用静态工具类。异常模型、`SnowflakeUtils`、`SecurityUtils`、`ResourceUtils` 等不依赖 Spring 容器即可单独调用；线程池 Bean、全局异常处理器等由自动配置装配。

## 核心功能

- 管理普通线程池与计划任务线程池：`ThreadPoolExecutorHolder`、`ScheduledThreadPoolExecutorHolder` 以静态单例形式持有执行器，提供幂等初始化与优雅/强制关闭。
- 以 `tutorials4j.toolkit.*` 绑定线程池参数，并在初始化时由 `withDefaults` 补齐默认值；普通线程池使用有界 `ArrayBlockingQueue`，拒绝任务时记录告警并抛出 `RejectedExecutionException`。
- 提供统一异常模型：`ErrorCode`、`CommonErrorCode`、`ErrorCodeException`、`BaseException`、`BaseRuntimeException`、`ErrorDetail`、`UnauthorizedException`、`TooManyRequestException`。
- `HandleException` 与 `GlobalWebExceptionHandler` 把异常转换为 Spring `ProblemDetail`，在响应属性 `errors` 中写入时间戳、traceId、异常类名、字段错误与附加参数；5xx 响应附带堆栈并按 error 级别记录日志，4xx 响应按 warn 级别记录。
- `GlobalWebExceptionHandler` 按异常类型映射状态码：`ErrorCodeException` 为 422，`TooManyRequestException` 为 429，`UnauthorizedException` 为 401，`ConstraintViolationException`/`BindException` 为 400，其余 `Exception` 为 500。
- `SpelMethodBasedExpressionEvaluator` 支持方法参数名变量、额外变量、Bean 引用、占位符解析与表达式缓存；缓存基于 `ConcurrentReferenceHashMap`。
- `SnowflakeUtils` 使用 Hutool `Snowflake` 生成 ID，从 JVM 系统属性 `TUTORIALS4J_WORKER_ID`、`TUTORIALS4J_DATACENTER_ID` 读取工作节点与数据中心编号，未设置或解析失败时使用 1。
- `SecurityUtils` 从 `SecurityContextHolder` 读取当前认证、账号、权限与角色；匿名认证视为未认证，角色名缺少 `ROLE_` 前缀时会自动补全。
- `SpringUtils` 继承 Hutool `SpringUtil`，`ResourceUtils` 封装 Spring `PathMatchingResourcePatternResolver`，`SimpleMultipartFile` 把 `Resource` 适配为 `MultipartFile`。
- 提供 `BeanCreator`、`Lockable`、`TaskRunner`、`ThrowingCallable` 等函数式接口，以及 `UserModel`、`UserInfo`、`UploadParams`、`GenderEnum`、`UserStatus`、`YesNoEnum` 与常量定义。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `autoconfigure.ToolkitAutoConfiguration` | 核心自动配置类，注册线程池、异常处理器与 SpEL 求值器 |
| `autoconfigure.ToolkitProperties` | `tutorials4j.toolkit` 配置属性根节点 |
| `autoconfigure.ScheduledExecutionOptions` | 计划任务线程池执行参数与默认值合并 |
| `autoconfigure.ThreadExecutionOptions` | 普通线程池执行参数与默认值合并 |
| `concurrent.ThreadPoolExecutorHolder` | 普通线程池单例、初始化与关闭 |
| `concurrent.ScheduledThreadPoolExecutorHolder` | 计划任务线程池单例、初始化与关闭 |
| `concurrent.SimpleNamedThreadFactory` | 按名称前缀与 daemon 标记创建线程 |
| `context.MethodBasedExpressionEvaluator` / `SpelMethodBasedExpressionEvaluator` | 基于方法上下文的表达式求值接口与 SpEL 实现 |
| `exception.*` | 错误码、异常类型、`ErrorDetail` |
| `web.HandleException` / `GlobalWebExceptionHandler` / `ErrorCategory` / `SimpleMultipartFile` | 异常处理契约、全局 Web 异常处理器、错误分类与上传文件适配 |
| `util.SpringUtils` / `SnowflakeUtils` / `SecurityUtils` / `ResourceUtils` | 容器访问、雪花 ID、安全上下文与资源访问工具 |
| `function.*` | `BeanCreator`、`Lockable`、`TaskRunner`、`ThrowingCallable` |
| `model.*` / `constant.*` | 用户与上传模型、枚举、默认常量、属性前缀与符号常量 |
| `src/main/resources` | 自动配置注册文件、启动 `banner.txt`、`static/favicon.ico` |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.core.autoconfigure.ToolkitAutoConfiguration` | 没有 `@ConditionalOnClass`、`@ConditionalOnProperty`、`@ConditionalOnWebApplication` 等条件，只要类在 classpath 上即生效；其 `GlobalWebExceptionHandler` Bean 依赖 `io.micrometer.tracing.Tracer` | `@EnableConfigurationProperties(ToolkitProperties.class)`；`@Import(SpringUtils.class)`；注册 `scheduledThreadPoolExecutorHolder`、`threadPoolExecutorHolder`（均以 `shutdown` 为销毁方法）、`GlobalWebExceptionHandler`、`SpelMethodBasedExpressionEvaluator` |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册了：

```text
tutorials4j.toolkit.core.autoconfigure.ToolkitAutoConfiguration
```

### 覆盖与关闭

本模块没有使用 `@ConditionalOnMissingBean`，也没有 `@ConditionalOnProperty` 开关。容器中自行声明同类型 Bean 不会让默认装配自动退让；需要替换默认实现时，应排除整个自动配置，或在理解冲突的前提下自行接管 Bean 定义。关闭方式示例：

```yaml
spring:
  autoconfigure:
    exclude: tutorials4j.toolkit.core.autoconfigure.ToolkitAutoConfiguration
```

线程池参数可直接通过配置覆盖；`ThreadPoolExecutorHolder.initExecutor` 与 `ScheduledThreadPoolExecutorHolder.initExecutor` 都只初始化一次，重复调用不会改变已创建的执行器。排除自动配置后，`SpringUtils` 也不会作为 Bean 注册。

## 配置项

前缀为 `tutorials4j.toolkit`。`ToolkitProperties` 中的字段本身是包装类型，未配置时为 `null`；自动配置初始化线程池时通过 `withDefaults` 补齐默认值。下表“默认值”列给出最终生效值。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.scheduled-thread-pool-executor.daemon` | Boolean | `false` | 计划任务线程是否为守护线程 |
| `tutorials4j.toolkit.scheduled-thread-pool-executor.core-pool-size` | Integer | `Runtime.availableProcessors() + 1` | 计划任务线程池核心线程数 |
| `tutorials4j.toolkit.scheduled-thread-pool-executor.thread-name-prefix` | String | `schedule-pool-` | 计划任务线程名称前缀 |
| `tutorials4j.toolkit.scheduled-thread-pool-executor.await-termination` | Boolean | `true` | 关闭时是否等待线程池终结 |
| `tutorials4j.toolkit.scheduled-thread-pool-executor.await-termination-period` | Duration | `30s` | 等待终结的超时时间 |
| `tutorials4j.toolkit.thread-pool-executor.daemon` | Boolean | `false` | 普通线程是否为守护线程 |
| `tutorials4j.toolkit.thread-pool-executor.core-pool-size` | Integer | `Runtime.availableProcessors() + 1` | 普通线程池核心线程数 |
| `tutorials4j.toolkit.thread-pool-executor.thread-name-prefix` | String | `thread-pool-` | 普通线程名称前缀 |
| `tutorials4j.toolkit.thread-pool-executor.await-termination` | Boolean | `true` | 关闭时是否等待线程池终结 |
| `tutorials4j.toolkit.thread-pool-executor.await-termination-period` | Duration | `30s` | 等待终结的超时时间 |
| `tutorials4j.toolkit.thread-pool-executor.maximum-pool-size` | Integer | `(Runtime.availableProcessors() + 1) * 2` | 最大线程数 |
| `tutorials4j.toolkit.thread-pool-executor.queue-capacity` | Integer | `1000` | 有界任务队列容量 |
| `tutorials4j.toolkit.thread-pool-executor.allow-core-thread-time-out` | Boolean | `true` | 是否允许核心线程空闲后回收；当前 Holder 未调用该设置，见注意事项 |
| `tutorials4j.toolkit.thread-pool-executor.keep-alive` | Duration | `1h` | 非核心线程空闲存活时间 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-core</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

线程池默认参数可以直接使用，本模块没有必须填写的 YAML 配置。但自动配置会创建 `GlobalWebExceptionHandler(Tracer)`，应用必须提供 `io.micrometer.tracing.Tracer` Bean（通常由 Spring Boot 的 Actuator/Tracing 桥接提供，测试中也可自定义 `@Bean`），否则启动时依赖注入会失败。

如需调整线程池，可使用：

```yaml
tutorials4j:
  toolkit:
    thread-pool-executor:
      core-pool-size: 8
      maximum-pool-size: 16
      queue-capacity: 2000
    scheduled-thread-pool-executor:
      core-pool-size: 4
```

## 依赖关系

- 本工程模块：无，是 toolkit 的底层模块。
- 关键第三方库：Spring Boot 4.2（`spring-boot-starter-validation`、配置处理器）、`spring-context-support`、`spring-web`、`spring-security-core`、`micrometer-tracing`、`jakarta.servlet-api`、Hibernate Validator、Apache Commons Lang3、Commons Collections4、Guava、Hutool（core/http/extra）、Jackson annotations、`swagger-core-jakarta`。
- 其中 `micrometer-tracing` 提供 `Tracer`/`Span` API；`spring-web` 提供 `ProblemDetail`、`MultipartFile` 与 `RestControllerAdvice`；`spring-security-core` 提供 `SecurityContextHolder`。

## 注意事项与扩展

- 自动配置无条件生效，且没有 Bean 回退条件；与自定义 Bean 共存时需注意类型冲突。要替换默认实现，优先排除 `ToolkitAutoConfiguration` 后自行装配。
- `GlobalWebExceptionHandler` 是宽泛的 `@RestControllerAdvice`，`@Order` 未指定值（默认最低优先级）。它用 `@ExceptionHandler(Exception.class)` 兜底为 500；若未引入 toolkit-webmvc/webflux，静态资源缺失等异常也会进入该分支。需要更精细处理时，应通过更高优先级的自定义 `@RestControllerAdvice` 覆盖。
- `ThreadExecutionOptions.allowCoreThreadTimeOut` 虽然会被绑定并合并默认值，但 `ThreadPoolExecutorHolder` 构造线程池时没有调用 `Executor.setAllowCoreThreadTimeOut`，当前该配置不改变线程池行为。
- 普通线程池的拒绝策略固定为记录告警后抛出 `RejectedExecutionException`，没有可配置的拒绝策略；线程池使用 `ArrayBlockingQueue`，队列满且线程数达到上限后会直接拒绝。
- `SimpleNamedThreadFactory` 创建线程时使用 `threadNamePrefix + "-"`，没有递增编号，多个线程可能同名。
- 两个 Holder 都是静态单例，`initExecutor` 幂等；`shutdown` 不会把 `executor` 置空，因此关闭后不能通过再次调用 `initExecutor` 重启。
- `SnowflakeUtils` 读取的是 JVM 系统属性（`System.getProperty`），不是 Spring Environment；部署时通过 `-D` 参数传入，取值非法会回退为 1。
- `SecurityUtils` 是静态工具接口，不注册为 Bean；它依赖 `SecurityContextHolder`，异步线程或未经过 Spring Security 过滤链的调用可能读不到认证信息。
- 全局异常处理器会把服务端异常的堆栈写入 `ErrorDetail` 并随响应返回；客户端异常只记录 warn 日志且不写堆栈。`ErrorDetail` 通过 `ProblemDetail.setProperty("errors", ...)` 暴露。
- 扩展点：实现 `ErrorCode` 自定义错误码、继承 `BaseRuntimeException` 定义业务异常、实现 `HandleException` 复用统一的 `ProblemDetail` 构造逻辑；`SpelMethodBasedExpressionEvaluator` 的 `createEvaluationContext`、`parseExpression` 为 `protected`，可用于定制求值上下文或表达式解析行为。
- 模块还携带 `banner.txt` 与 `static/favicon.ico` 两个 classpath 资源；应用若不自带同名资源，引入本模块后它们会参与 Spring Boot 资源查找。

## 相关文档

- [034-公共模块-基于SpEL的方法参数表达式求值器设计与实现](../../docs/blog/034.md)
- [052-核心模块-Java线程池封装实践：`ExecutorServiceHolder` 设计与实现](../../docs/blog/052.md)
- [068-公共模块-Spring Boot 全局异常处理与参数校验实战（上）：架构设计与响应封装](../../docs/blog/068.md)
- [069-公共模块-Spring Boot 全局异常处理与参数校验实战（下）：校验异常精细化处理与 WebFlux 适配](../../docs/blog/069.md)
- [076-核心模块-构建优雅的Java异常处理框架：从错误码到全局异常处理](../../docs/blog/076.md)
