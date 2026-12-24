# Sa-Token 安全工具包

> 面向 Servlet 与响应式 Web 应用的 Sa-Token 鉴权装配、策略组合与 Spring Security 上下文桥接工具包（`toolkit-sa-token`）。

## 模块简介

本模块在 Sa-Token 原生过滤器、拦截器之上做“按名称装配”的二次封装：开发者把鉴权策略、前置策略和参数函数以 Spring Bean 形式注册，再通过配置决定启用哪些名称，从而避免在启动类里手工拼装 `SaServletFilter`。所有 Sa-Token 异常统一转成 Spring `ProblemDetail`，可直接在 REST 响应中输出。

模块位于 `toolkit` 聚合下，依赖 `toolkit-core`，并以 optional 方式依赖 `toolkit-webmvc`、Sa-Token 的 WebMVC/Reactor 适配与 OAuth2 适配。Servlet 场景下自动注册 `SaServletFilter`、`SecurityContextServletFilter` 和 `SaInterceptor`；响应式场景下注册 `SaReactorFilter`；两种场景分别受 Web 应用类型条件约束。

典型使用场景：基于 Sa-Token 的后台/微服务鉴权；需要登录校验、白名单/黑名单 URL、Same-Token 服务间校验；需要把 Sa-Token 会话转换为 Spring Security 上下文；需要 OAuth2 模式下访问令牌异常的 401 响应。

## 核心功能

- 命名鉴权策略组合：`CompositeSaFilterAuthStrategy.newInstanceBy(...)` 按配置名称筛选并按顺序执行，名称不匹配的策略被忽略。
- 命名参数函数组合：`CompositeSaParamFunction.newInstanceBy(...)` 为 `SaInterceptor` 提供 `checkLogin` 等参数函数。
- 内置 7 个过滤器策略：`logging`、`blockUrls`、`whiteUrls`、`checkLogin`、`sameToken`、`cors`、`optionsMethod`。
- 过滤器异常统一处理：先将 Sa-Token 异常映射为 `ProblemDetail`，再写入响应状态码；`SaTokenException` 同时通过 `@RestControllerAdvice` 覆盖控制器异常。
- 按 OAuth2 类是否存在切换异常策略：缺少 `SaOAuth2Exception` 时用 `CommonFilterErrorStrategy`，存在时用 `OAuth2FilterErrorStrategy`。
- Spring Security 上下文桥接：`SecurityContextServletFilter` 读取请求头 `X-Login-Id`，从 Sa-Token 会话还原 `UserModel` 与权限集合，请求结束后清理上下文。
- Sa-Token 日志桥接：`SaLogForSlf4j` 把 Sa-Token 日志输出到 SLF4J；`fatal` 以 ERROR 级别输出。
- 权限缓存扩展点：`ToolkitStpInterface` 对“登录 ID → 角色列表”和“角色 → 权限列表”使用 `SaTokenDao` 缓存，子类只负责提供数据查询。
- 常用静态工具：`SaTokenToolkitUtils` 提供登录 ID、会话用户、权限/角色、`GrantedAuthority` 与 OAuth2 访问令牌读取方法。
- JSON 反序列化白名单：`META-INF/satoken/sa-json-type.list` 允许 `UserInfo`、`UserModel`、`ZoneId` 参与多态 JSON 反序列化。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.satoken.autoconfigure.SaTokenSecurityToolkitAutoConfiguration` | 基础自动配置：日志桥接、策略/参数函数、异常处理策略 |
| `...autoconfigure.WebmvcSaTokenSecurityToolkitAutoConfiguration` | Servlet 入口：`SaServletFilter`、安全上下文过滤器、WebMvc 拦截器 |
| `...autoconfigure.ReactorSaTokenSecurityToolkitAutoConfiguration` | 响应式入口：`SaReactorFilter` |
| `...autoconfigure.SaTokenSecurityToolkitProperties` | 过滤器、拦截器、权限缓存三组配置 |
| `...strategy.CompositeSaFilterAuthStrategy` / `NamedSaFilterAuthStrategy` | 策略组合与命名扩展接口 |
| `...strategy.BlockUrlsSaFilterAuthStrategy` / `WhiteUrlsSaFilterAuthStrategy` | 禁止访问、白名单放行 |
| `...strategy.CheckLoginSaFilterAuthStrategy` / `SameTokenSaFilterAuthStrategy` | 登录状态校验、Same-Token 校验 |
| `...strategy.CorsSaFilterAuthStrategy` / `OptionsMethodSaFilterAuthStrategy` | CORS 响应头、OPTIONS 预检放行 |
| `...strategy.LoggingSaFilterAuthStrategy` | 鉴权路径调试日志 |
| `...strategy.CommonFilterErrorStrategy` / `OAuth2FilterErrorStrategy` | Sa-Token 异常到 `ProblemDetail` 的转换 |
| `...func.CompositeSaParamFunction` / `NamedSaParamFunction` / `CheckLoginSaParamFunction` | 拦截器参数函数组合与内置登录校验 |
| `...filter.SecurityContextServletFilter` | 基于会话还原 Spring Security 上下文 |
| `...support.ToolkitStpInterface` | 抽象权限/角色接口及缓存模板 |
| `...util.SaTokenToolkitUtils` | 会话、权限、OAuth2 等静态工具 |
| `...component.SaLogForSlf4j` | Sa-Token 日志桥接 |
| `...exception.BlockUrlException` | 黑名单 URL 命中异常（继承 `SaTokenException`） |
| `src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 3 个自动配置类注册 |
| `src/main/resources/META-INF/satoken/sa-json-type.list` | Sa-Token JSON 多态类型白名单 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `SaTokenSecurityToolkitAutoConfiguration` | 无显式条件（`@AutoConfiguration`） | `SaLogForSlf4j`、`CompositeSaFilterAuthStrategy`、`CompositeSaParamFunction`、`CheckLoginSaParamFunction`、`BlockUrls`/`CheckLogin`/`Logging`/`SameToken`/`WhiteUrls`/`OptionsMethod`/`Cors` 策略，以及二选一的过滤器异常策略 |
| `WebmvcSaTokenSecurityToolkitAutoConfiguration` | `@ConditionalOnClass(SaServletFilter)` 且 `@ConditionalOnWebApplication(SERVLET)` | `SaServletFilter`（include/exclude、认证策略、前置策略、异常策略）、`SecurityContextServletFilter`、注册 `SaInterceptor` 的 `WebMvcConfigurer` |
| `ReactorSaTokenSecurityToolkitAutoConfiguration` | `@ConditionalOnClass(SaReactorFilter)` 且 `@ConditionalOnWebApplication(REACTIVE)` | `SaReactorFilter`（include/exclude、认证策略、前置策略、异常策略） |

异常策略内部还按类路径条件分支：`CommonStrategyConfig` 在缺少 `cn.dev33.satoken.exception.SaOAuth2Exception` 时生效；`OAuth2StrategyConfig` 在该类存在时生效。

### 自动配置注册

`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 依次注册上述 3 个类。Servlet/响应式类由各自的 Web 应用类型与类路径条件决定是否加载；基础配置始终加载。

### 覆盖与关闭

- 本模块没有 `@ConditionalOnProperty`，也没有对策略、过滤器等 Bean 使用 `@ConditionalOnMissingBean`；排除方式为 `spring.autoconfigure.exclude` 指定对应自动配置类。
- 策略与参数函数通过 `ObjectProvider<NamedSaFilterAuthStrategy>` / `ObjectProvider<NamedSaParamFunction>` 收集，属于“追加式扩展”：自定义实现接口并注册为 Bean 即可被组合。
- 策略是否执行由 `auth-strategies` / `before-auth-strategies` 的名称决定；`authStrategies`、`beforeAuthStrategies`、`paramFunctions` 默认均为空列表，意味着开箱状态下筛选器不做鉴权、拦截器不执行参数函数。
- 策略名称常量见 `SaTokenToolkitUtils`：`logging`、`blockUrls`、`whiteUrls`、`checkLogin`、`sameToken`、`cors`、`optionsMethod`；参数函数名称为 `checkLogin`。
- OAuth2 异常策略由依赖类自动切换，不需要显式配置。

## 配置项

前缀：`tutorials4j.toolkit.security.sa-token`（`SaTokenSecurityToolkitProperties`）。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `filter.include-urls` | `List<String>` | `/**` | 过滤器拦截的 URL |
| `filter.exclude-urls` | `List<String>` | 空列表 | 过滤器放行的 URL |
| `filter.white-urls` | `List<String>` | 空列表 | 白名单 URL，命中后停止后续鉴权 |
| `filter.block-urls` | `List<String>` | 空列表 | 禁止访问的 URL |
| `filter.auth-strategies` | `List<String>` | 空列表 | 参与鉴权的策略名称 |
| `filter.before-auth-strategies` | `List<String>` | 空列表 | 鉴权前执行的策略名称 |
| `interceptor.param-functions` | `List<String>` | 空列表 | 拦截器执行的参数函数名称 |
| `interceptor.handle-annotation` | `boolean` | `true` | 是否同时处理 Sa-Token 注解 |
| `interceptor.include-path-patterns` | `List<String>` | `/**` | 拦截器包含的路径模式 |
| `interceptor.exclude-path-patterns` | `List<String>` | 空列表 | 拦截器排除的路径模式 |
| `permission.role-key-prefix` | `String` | `satoken:role-find-permission:` | 角色权限缓存键前缀 |
| `permission.role-key-expired` | `Duration` | `30m` | 角色权限缓存过期时间 |
| `permission.user-key-prefix` | `String` | `satoken:user-find-role:` | 用户角色缓存键前缀 |
| `permission.user-key-duration` | `Duration` | `30m` | 用户角色缓存过期时间 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-sa-token</artifactId>
    <version>${revision}</version>
</dependency>
```

Servlet 场景还需提供 `toolkit-webmvc` 与 Sa-Token WebMVC 适配（或直接引入 `assembly-resource-service-starter`）；响应式场景需提供 Sa-Token Reactor 适配。

### 最简配置

```yaml
tutorials4j:
  toolkit:
    security:
      sa-token:
        filter:
          include-urls: /**
          exclude-urls: /swagger-ui/*,/v3/api-docs/**
          auth-strategies:
            - logging
            - blockUrls
            - whiteUrls
            - checkLogin
          before-auth-strategies:
            - cors
            - optionsMethod
          block-urls:
            - /internal/**
          white-urls:
            - /public/**
        interceptor:
          include-path-patterns: /**
          exclude-path-patterns: /swagger-ui/*
          handle-annotation: true
          param-functions:
            - checkLogin
        permission:
          role-key-expired: 30m
          user-key-duration: 30m
```

## 依赖关系

| 依赖 | 作用 |
| --- | --- |
| `toolkit-core` | 常量、用户模型、`UnauthorizedException`、`HandleException`、配置前缀 |
| `toolkit-webmvc`（optional） | `HeaderUtils`，供安全上下文过滤器读取登录 ID 请求头 |
| `sa-token-core` / `sa-token-jackson3` | Sa-Token 核心与 JSON 序列化 |
| `sa-token-spring-boot-webmvc-v3v4-common`（optional） | Servlet 过滤器、拦截器、异常类型 |
| `sa-token-spring-boot-reactor-v3v4-common`（optional） | `SaReactorFilter` |
| `sa-token-oauth2`（optional） | OAuth2 异常类型，存在时启用对应异常策略 |

## 注意事项与扩展

- `CompositeSaFilterAuthStrategy` 依据名称精确匹配，未知名称不会报错而是被静默跳过；配置前请核对常量名称。
- `CommonFilterErrorStrategy` / `OAuth2FilterErrorStrategy` 构造依赖 `io.micrometer.tracing.Tracer`，容器需提供该 Bean。
- 异常映射：未登录为 401，权限/角色/禁用/黑名单/Same-Token 无效为 403，其他 Sa-Token 异常为 422，非 Sa-Token 异常交给 `HandleException` 返回 500。
- `SecurityContextServletFilter` 使用 `X-Login-Id` 信任请求头，仅适用于可信网关/服务间调用场景，过滤器顺序为 `SaTokenConsts.ASSEMBLY_ORDER + 1`。
- `ToolkitStpInterface` 是抽象类，不会自动注册；子类需实现 `getAllPermissions`、`getPermissionsByRole`、`getRoleByUsername` 并注册为 Bean。角色 `admin` 命中时会取全部权限。
- 权限缓存直接写入 `SaManager.getSaTokenDao()`，依赖已配置的 Sa-Token 持久层（如 Redis）才能跨实例共享。
- 自定义策略时实现 `NamedSaFilterAuthStrategy` 并覆盖 `getName()`；自定义参数函数实现 `NamedSaParamFunction`。

## 相关文档

暂无
