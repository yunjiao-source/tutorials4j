# 网关微服务

> 基于 Spring Cloud Gateway WebFlux 的响应式统一入口（artifactId: `service-gateway`），默认端口 9801，聚合路由、Sa-Token 鉴权、Sentinel 限流与可观测性。

## 模块简介

`service-gateway` 是本工程的可执行网关微服务，负责把外部请求按路径路由到内部服务，并在入口处完成认证、鉴权、限流和请求头透传。它采用 Spring Cloud Gateway 的响应式 WebFlux 技术栈，通过 Nacos 完成服务发现与配置导入。

网关自身没有业务控制器，核心代码集中在启动类、JPA/安全配置、全局过滤器、Sa-Token 权限接口和 Sentinel 异常处理。路由规则、Sa-Token 策略与 Sentinel 规则来自 Nacos；仓库中的 [docs/nacos/service-gateway.yaml](../../docs/nacos/service-gateway.yaml) 提供了当前示例配置。

模块适用于微服务架构的统一流量入口场景。它依赖 `feature-upms-service` 与 MySQL 完成角色、权限查询，依赖 Redis 保存 Sa-Token 会话，并引入 AMQP 消息总线启动器；部署时需同时准备 Nacos、MySQL、Redis、RabbitMQ 等中间件。

## 核心功能

- 响应式路由：使用 `spring-cloud-starter-gateway-server-webflux`，路由目标通过 `lb://` 交给 Spring Cloud LoadBalancer 寻址，示例路由使用 `StripPrefix=2` 去掉 `/api/{service}` 前缀。
- 路由来源：仓库示例路由位于 Nacos 配置的 `spring.cloud.gateway.server.webflux.routes`；应用通过 `spring.config.import` 导入公共配置与 `service-gateway.yaml`。
- 入口鉴权：`toolkit-sa-token` 在响应式 Web 应用中注册 `SaReactorFilter`，按配置执行 `logging`、`blockUrls`、`whiteUrls`、`checkLogin` 鉴权策略，前置执行 `cors`、`optionsMethod`。
- 身份透传：`HttpHeaderAppendFilter` 作为 `GlobalFilter`，为下游请求追加 Sa-Token 的 Same-Token 与 `X-Login-Id`（常量 `DefaultConsts.HTTP_HEADER_LOGIN_ID`）。
- 权限数据：`DefaultStpInterface` 继承 `ToolkitStpInterface`，从 UPMS 的 Permission、Role、User 服务查询权限与角色；`admin` 角色返回全部启用权限，结果按角色/用户缓存。
- 流量治理：引入 Sentinel Spring Cloud Gateway 适配器，规则通过 Nacos 数据源加载 `gw-flow`、`gw-api-group`、`authority` 三类规则；`SentinelExceptionHandler` 将 `BlockException` 转为 429、`NotFoundException` 转为 503。
- 可观测性：引入 Actuator 与 Prometheus，链路追踪使用 Brave 实现，启动时开启 Reactor 自动上下文传播；示例配置开启 Gateway 指标。
- 基础设施集成：Nacos 服务注册与配置导入、Redis（Sa-Token 与缓存）、Spring Cloud Bus AMQP、Caffeine、BCrypt 密码编码器。
- 启动类显式调用 `Hooks.enableAutomaticContextPropagation()`，用于在 Reactor 链路中保持 Micrometer Tracing 上下文。

### 仓库示例路由

以下路由取自 [docs/nacos/service-gateway.yaml](../../docs/nacos/service-gateway.yaml)，实际 Nacos 配置可能不同：

| 路由 ID | Path 断言 | 目标 | 过滤器 |
| --- | --- | --- | --- |
| `service-test-route` | `/api/test/**` | `lb://service-test` | `StripPrefix=2`、`AddRequestHeader=X-Gateway-Source, service-gateway` |
| `service-gateway-route` | `/api/gateway/**` | `lb://service-gateway` | `StripPrefix=2` |
| `service-uaa-route` | `/api/uaa/**` | `lb://service-uaa` | `StripPrefix=2` |
| `service-system-route` | `/api/system/**` | `lb://service-system` | `StripPrefix=2` |
| `service-ai` | `/api/ai/**` | `lb://service-ai` | `StripPrefix=2` |
| `service-ai-mcp` | `/api/ai-mcp/**` | `lb://service-ai-mcp` | `StripPrefix=2` |

示例路由中没有 `/api/oss/**`；`service-oss` 当前通过 `lb://service-oss` 被 HTTP Service 客户端直接调用，若需经由网关访问，需要新增路由。

### 生产级网关能力对照

| 能力域 | 通用生产级要求 | 本模块现状 |
| --- | --- | --- |
| 统一接入与动态路由 | 动态路由、服务发现、多断言、路径重写 | 路由集中在 Nacos 的 `service-gateway.yaml`，使用 `lb://` 与 `StripPrefix`；代码中没有数据库路由、路由管理 API 或自定义断言 |
| 安全防护与认证授权 | 统一认证、RBAC、令牌中继、传输安全 | Sa-Token 过滤器与 UPMS 权限查询已接入，Same-Token 与登录 ID 已透传；TLS/IP 黑白名单/防重放等未在本模块代码中实现 |
| 流量治理与稳定性 | 限流、熔断、超时、重试、灰度、负载均衡 | 通过 Sentinel Gateway 规则与 LoadBalancer 实现限流和寻址；重试、超时、灰度/权重路由未在仓库配置中定义 |
| 可观测性 | 指标、追踪、访问日志、健康检查 | Actuator、Prometheus、Brave 追踪已接入；没有自定义结构化访问日志实现 |
| 运维与高可用 | 多实例、配置热更新、缓存、CORS、性能调优 | Nacos 配置/发现、CORS 前置策略已接入，服务可无状态多实例部署；响应缓存、集群编排和性能参数不在本模块代码中 |

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`GatewayServiceApplication`](src/main/java/tutorials4j/service/gateway/GatewayServiceApplication.java) | 启动类，`@SpringBootApplication`，开启 Reactor 上下文传播 |
| [`GatewayServiceConfiguration`](src/main/java/tutorials4j/service/gateway/config/GatewayServiceConfiguration.java) | 扫描 UPMS 实体与 Repository，注册 Sentinel 异常处理器与 `BCryptPasswordEncoder` |
| [`HttpHeaderAppendFilter`](src/main/java/tutorials4j/service/gateway/satoken/HttpHeaderAppendFilter.java) | 全局过滤器，追加 Same-Token 与 `X-Login-Id` |
| [`DefaultStpInterface`](src/main/java/tutorials4j/service/gateway/satoken/DefaultStpInterface.java) | Sa-Token 权限接口实现，查询 UPMS 的角色与权限 |
| [`SentinelExceptionHandler`](src/main/java/tutorials4j/service/gateway/sentinel/SentinelExceptionHandler.java) | 全局异常处理，处理限流与无效服务异常 |
| [`application.yml`](src/main/resources/application.yml) | 端口、应用名、Nacos 配置导入与服务发现配置 |
| [`sentinel.yml`](src/main/resources/sentinel.yml) | Sentinel 控制台与三类 Nacos 规则数据源 |
| [`service-gateway.yaml`](../../docs/nacos/service-gateway.yaml) | 仓库示例：路由、Sa-Token 策略、Gateway 指标与 Actuator 配置 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ReactorSaTokenSecurityToolkitAutoConfiguration` | classpath 存在 `SaReactorFilter` 且为响应式 Web 应用 | 创建 `SaReactorFilter`，配置 include/exclude URL、鉴权策略、前置策略与异常策略 |
| `SaTokenSecurityToolkitAutoConfiguration` | 自动配置加载 | 绑定 `tutorials4j.toolkit.security.sa-token`，注册日志桥接、策略 Bean、异常策略 |
| `WebfluxToolkitAutoConfiguration` | 响应式 Web 应用，且容器中没有同类型 Bean | 注册 `GlobalWebfluxExceptionHandler` |
| `ServiceUpmsFeatureAutoConfiguration` | 自动配置加载 | 开启异步与缓存，扫描 `tutorials4j.feature.upms.service`，绑定 `UpmsFeatureProperties` |

### 自动配置注册

- 本模块没有自有的 `AutoConfiguration.imports` 或 `@AutoConfiguration` 类；`@SpringBootApplication` 扫描 `tutorials4j.service.gateway` 下的配置与组件。
- 自动配置通过依赖模块的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 装配，包括 `toolkit-sa-token`、`toolkit-webflux`、`feature-upms-service` 等。
- Spring Cloud Gateway、Sentinel、Nacos、Sa-Token 的自动配置由对应 Starter 提供。

### 覆盖与关闭

- 鉴权行为通过 `tutorials4j.toolkit.security.sa-token.filter.*` 控制：可调整 include/exclude URL、白名单、禁止访问 URL、鉴权策略与前置策略；当前示例的 `white-urls`、`block-urls` 仍是 `/xxxx/**` 占位。
- 可以通过 `spring.autoconfigure.exclude` 排除 `ReactorSaTokenSecurityToolkitAutoConfiguration` 等自动配置；排除前需评估对鉴权与异常处理的影响。
- Sentinel 规则通过 Nacos 的 `sentinel-gateway-flow-rules.json`、`sentinel-gateway-api-groups.json`、`sentinel-gateway-authority-rules.json` 调整；控制台地址由环境变量覆盖。
- 路由、Gateway 指标与 Actuator 网关端点权限通过 Nacos 配置调整，实际以部署配置为准。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项，以下为 `application.yml`、`sentinel.yml` 与导入配置中的关键项；除模块自有 YAML 外，其余由 Spring Boot、Spring Cloud 或第三方提供。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9801` | HTTP 监听端口 |
| `spring.application.name` | string | `service-gateway` | 应用名与服务注册名 |
| `spring.config.import` | 列表 | 见源码 | 导入 Nacos 公共配置与 `service-gateway.yaml`，并加载本地 `sentinel.yml`；未导入 `security.yaml` |
| `spring.cloud.nacos.discovery.server-addr` | string | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` | Nacos 地址 |
| `spring.cloud.nacos.discovery.namespace` | string | `${TUTORIALS4J_NACOS_NAMESPACE:public}` | Nacos 命名空间 |
| `spring.cloud.nacos.discovery.group` | string | `DEFAULT_GROUP` | 服务发现分组 |
| `spring.cloud.nacos.discovery.username` / `password` | string | `nacos` / `nacos` | Nacos 认证信息，可由环境变量覆盖 |
| `spring.cloud.sentinel.transport.dashboard` | string | `${TUTORIALS4J_SENTINEL_DASHBOARD_ADDR:127.0.0.1:8080}` | Sentinel 控制台地址 |
| `spring.cloud.sentinel.eager` | boolean | `true` | 启动时立即连接 Sentinel |
| `spring.cloud.sentinel.datasource.gw-flow` | object | 见 `sentinel.yml` | Nacos 数据源，规则文件 `sentinel-gateway-flow-rules.json`，`rule-type: gw-flow` |
| `spring.cloud.sentinel.datasource.gw-api-group` | object | 见 `sentinel.yml` | 规则文件 `sentinel-gateway-api-groups.json`，`rule-type: gw-api-group` |
| `spring.cloud.sentinel.datasource.authority` | object | 见 `sentinel.yml` | 规则文件 `sentinel-gateway-authority-rules.json`，`rule-type: authority` |
| `tutorials4j.toolkit.security.sa-token.filter.include-urls` | 列表 | `/**` | Sa-Token 过滤器拦截范围，示例值 `/**` |
| `tutorials4j.toolkit.security.sa-token.filter.exclude-urls` | 列表 | 空 | 放行路径，示例为 `/api/*/openapi/**` |
| `tutorials4j.toolkit.security.sa-token.filter.auth-strategies` | 列表 | 空（示例覆盖） | 示例为 `logging, blockUrls, whiteUrls, checkLogin` |
| `tutorials4j.toolkit.security.sa-token.filter.before-auth-strategies` | 列表 | 空（示例覆盖） | 示例为 `cors, optionsMethod` |
| `tutorials4j.toolkit.security.sa-token.filter.white-urls` / `block-urls` | 列表 | 空 | 白名单与禁止访问 URL，示例仍为占位值 |
| `spring.cloud.gateway.server.webflux.routes` | 列表 | 无（示例中定义） | 路由定义，来自 Nacos 示例配置 |
| `spring.cloud.gateway.metrics.enabled` | boolean | `true` | Gateway 指标开关（示例配置显式开启） |
| `management.endpoint.gateway.access` | string | `read-only`（示例配置） | Actuator 网关端点访问级别 |

公共 Nacos 配置还会提供 `spring.datasource.*`、`spring.jpa.*`、`spring.data.redis.*`、`spring.cloud.bus.*` 等配置；模块本身未导入 `mq.yaml`，RabbitMQ 地址采用 Spring Boot 默认值或部署环境覆盖，以实际部署配置为准。

## 快速开始

### 启动方式与最简配置

启动类：`tutorials4j.service.gateway.GatewayServiceApplication`。本模块未定义 Profile，默认加载 `application.yml` 并通过 `spring.config.import` 拉取 Nacos 配置。

```yaml
server:
  port: 9801
spring:
  application:
    name: service-gateway
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
```

完整配置见 [application.yml](src/main/resources/application.yml)。启动前需要 Nacos 中可用的公共配置（数据源、JPA、Redis、管理端点等）以及 `service-gateway.yaml` 中的路由与安全策略；数据库、Redis、RabbitMQ 需要可连接。构建后可执行：

```bash
mvn -pl service/service-gateway -am spring-boot:run
```

### Maven 依赖（关键项）

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.feature</groupId>
    <artifactId>feature-upms-service</artifactId>
    <version>${revision}</version>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway-server-webflux</artifactId>
</dependency>
```

## 依赖关系

- 工程内依赖：`toolkit-cache-caffeine`、`feature-upms-service`、`toolkit-webflux`、`toolkit-sa-token`、`assembly-bus-amqp-starter`。
- 关键第三方依赖：Spring Cloud Gateway WebFlux、Nacos Discovery/Config、Spring Cloud LoadBalancer、Sentinel + Gateway 适配器 + Nacos 数据源、Sa-Token Reactor/Redis、Actuator、Prometheus、Brave 链路追踪、Caffeine。
- `feature-upms-service` 提供用户、角色、权限实体与服务；网关通过 `GatewayServiceConfiguration` 扫描 UPMS 实体与仓库，并用 `DefaultStpInterface` 完成权限查询。
- `assembly-bus-amqp-starter` 引入 Spring Cloud Bus 与 RabbitMQ；`feature-upms-service` 还间接带来 Redis 缓存能力。

## 注意事项与扩展

- 仓库示例路由没有 `/api/oss/**`，直接访问网关无法到达 `service-oss`；若需暴露对象存储接口，应在 Nacos 中新增路由并确认 `StripPrefix` 与服务路径匹配。
- 示例中的 `white-urls` 和 `block-urls` 仍是 `/xxxx/**` 占位，生产使用前必须按真实路径调整。
- `DefaultStpInterface` 在响应式网关的鉴权路径中调用 JPA 服务查询角色与权限，属于阻塞访问；高并发下需评估对事件循环线程的影响，必要时增加缓存或调整查询策略。
- `HttpHeaderAppendFilter` 在响应式链中使用 `SaReactorSyncHolder` 设置上下文并在 `finally` 中清理；修改过滤器顺序或新增过滤器时需保持该上下文生命周期正确。
- `SentinelExceptionHandler` 同时作为 Bean 和 `@RestControllerAdvice` 注册，返回 `ProblemDetail`；调整异常处理策略时注意与 `toolkit-webflux` 的全局异常处理器共存。
- 示例 Actuator 暴露范围来自 `management.yaml`，包含 `health,info,prometheus,metrics`；若要使用 `/actuator/gateway/routes` 等端点，需要额外确认暴露配置。
- 本模块不包含 TLS、IP 黑白名单、防重放、响应缓存、灰度/权重路由、重试或超时配置；这些属于扩展项，需结合网关插件或 Nacos 配置补充。

## 相关文档

暂无
