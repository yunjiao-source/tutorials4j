# AI MCP 服务端

> 基于 Spring AI MCP Server 暴露天气、工单工具的 MCP 服务端，`artifactId` 为 `service-ai-mcp`（`yunjiao-source.tutorials4j.service`）。

## 模块简介

`service-ai-mcp` 是 `service` 聚合工程中的可执行 Spring Boot 服务，默认端口 `9805`。它使用 `spring-ai-starter-mcp-server-webmvc` 把 Spring Bean 中被注解标记的方法暴露为 MCP Tool/Resource，默认以 Streamable HTTP 方式对外提供 JSON-RPC 服务。

本模块的定位是“被 AI 客户端调用的工具提供方”：`service-ai` 通过 `spring.ai.mcp.client.streamable-http` 将它配置为 MCP 服务器，其他兼容 MCP 的客户端也可直接连接。工具实现以教学演示为主，工单数据保存在进程内，天气为模拟结果。

借助 `spring-ai-alibaba-starter-mcp-registry`，服务还会把自身注册到 Nacos 的 MCP 注册中心，供客户端按服务发现的方式查找；该注册与普通 Spring Cloud 服务发现是两套配置。

## 核心功能

- MCP Tool：`WeatherTools.getWeather(city)` 按城市返回模拟天气；`WeatherTools.queryWeatherByCityDate(WeatherRequest)` 返回 `WeatherResponse`，内部模拟 2 秒外部调用。
- MCP Tool：`TicketTools.createTicket(title)` 创建工单并返回 `Ticket`；工具名分别为 `getWeather`、`queryWeatherByCityDate`、`create_ticket`。
- MCP Resource：`TicketTools.listTickets()` 暴露 `tickets://all`，JSON 格式返回全部工单，每个工单同时生成 `tickets://{id}` 的资源项。
- 注解扫描：所有工具/资源通过 `@McpTool`、`@McpResource`、`@McpToolParam` 声明，`spring.ai.mcp.server.annotation-scanner.enabled` 控制扫描。
- 工单存储：`TicketService` 使用静态 `ConcurrentHashMap`，启动时预置 100 条“标题N”数据，新增 ID 自增，重启即丢失。
- 协议配置：Nacos 示例使用 `STATELESS` 协议、`SYNC` 执行类型、Streamable HTTP 端点 `/mcp`；另提供 `MODERN` 协议示例。
- Nacos 注册中心：`spring.ai.alibaba.mcp.nacos.register` 示例将服务注册到 `mcp-server` 分组，服务名 `custom-mcp-server`。
- 身份透传：`service-ai` 的 MCP 客户端会附加 Sa-Token Same-Token 与登录账号请求头，本模块工具内通过 `SecurityUtils.getAccount()` 记录调用账号。
- 可运行示例：`src/test/resources/streamable.http` 与 `sse.http` 分别给出 Streamable HTTP 和旧版 SSE 的 JSON-RPC 调用样例，便于用 HTTP 客户端验证。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.service.ai.mcp.AiMcpServiceApplication` | 启动类，`@SpringBootApplication`，扫描 `tutorials4j.service.ai.mcp`。 |
| `...mcp.config.AiMcpServiceConfiguration` | 普通 `@Configuration`，仅打印 trace 日志，不注册业务 Bean。 |
| `...mcp.tool.WeatherTools` | 两个 `@McpTool` 方法：按城市查询、按城市和日期查询；后者接收 `WeatherRequest` 并返回 `WeatherResponse`。 |
| `...mcp.tool.TicketTools` | `@McpTool(name="create_ticket")` 与 `@McpResource(uri="tickets://all")`。 |
| `...mcp.service.TicketService` | 内存工单仓储，提供 `create`、`findAll`。 |
| `...mcp.mdoel.WeatherRequest` / `WeatherResponse` / `Ticket` | 工具入参/返回模型；`WeatherRequest` 字段带 `@ToolParam`，响应字段带 `@JsonPropertyDescription`。 |
| `src/test/resources/streamable.http` | Streamable HTTP JSON-RPC 用例（`initialize`、`tools/call`）。 |
| `src/test/resources/sse.http` | 旧版 SSE 端点 `GET /sse`、`POST /mcp/messages` 用例。 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `AiMcpServiceConfiguration`（普通 `@Configuration`，不是自动配置） | 被启动类组件扫描，无额外条件 | 仅 `@PostConstruct` trace 日志；不装配 Bean。 |
| Spring AI MCP Server 自动配置（依赖 starter 提供） | `spring-ai-starter-mcp-server-webmvc` 在类路径且 `spring.ai.mcp.server.enabled` 未禁用 | 根据 `spring.ai.mcp.server.*` 装配 MCP Server、协议端点、注解扫描器与变更通知能力。 |
| Spring AI Alibaba MCP Registry 自动配置（依赖 starter 提供） | `spring-ai-alibaba-starter-mcp-registry` 在类路径并配置 `spring.ai.alibaba.mcp.nacos.*` | 将 MCP 服务注册到 Nacos，配置注册开关、分组、服务名等。 |

### 自动配置注册

本模块 `src/main/resources` 下没有 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，也没有 `@AutoConfiguration`。启动入口为 `AiMcpServiceApplication`，通过 `@SpringBootApplication` 组件扫描加载 `WeatherTools`、`TicketTools`、`TicketService`、配置类等。

MCP 协议端点、工具扫描器、Nacos 注册等由依赖 starter 自动装配；本模块不自行创建 `McpSyncServer` 或 `ToolCallbackProvider`。

### 覆盖与关闭

- 关闭 MCP Server：在 Nacos 设置 `spring.ai.mcp.server.enabled: false`（Spring AI 属性）。
- 关闭 Nacos 注册：`spring.ai.alibaba.mcp.nacos.register.enabled: false`。
- 关闭注解扫描：`spring.ai.mcp.server.annotation-scanner.enabled: false`；此时 `@McpTool`/`@McpResource` 不会被自动发现。
- 协议与端点：`spring.ai.mcp.server.protocol`、`streamable-http.mcp-endpoint`、`modern.*` 均属 Spring AI，仓库示例给出 `STATELESS` 与 `MODERN` 两种写法。
- 业务工具替换：`WeatherTools`、`TicketTools` 是普通 `@Component`，无 `@ConditionalOnMissingBean`；替换时需处理 Bean 冲突或修改实现。
- 工单存储没有持久化、清理或容量控制，扩展为数据库/外部服务时需要替换 `TicketService`。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value` 配置项，全部配置来自 `application.yml` 与 Spring AI / Spring AI Alibaba / Spring Cloud Alibaba。下表“示例”来自 `docs/nacos/service-ai-mcp.yaml` 及 `application.yml`。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9805` | 服务端口。 |
| `server.shutdown` | String | `graceful` | 优雅停机。 |
| `spring.application.name` | String | `service-ai-mcp` | 服务名，用于 Nacos。 |
| `spring.config.import` | List | 见下文 | 导入 common 组环境、基础、监控、日志、数据源、JPA、Redis、安全配置（`mq`、`cache` 被注释）及 `service-ai-mcp.yaml`。 |
| `spring.cloud.nacos.discovery.*` | String | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` 等 | Nacos 服务发现配置。 |
| `spring.ai.alibaba.mcp.nacos.{server-addr,namespace,username,password}` | String | 示例 `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}`、`${TUTORIALS4J_NACOS_NAMESPACE:public}`、`nacos`、`nacos` | MCP 注册中心使用的 Nacos 连接。 |
| `spring.ai.alibaba.mcp.nacos.register.enabled` | boolean | `true` | 是否自动注册 MCP 服务。 |
| `spring.ai.alibaba.mcp.nacos.register.service-group` | String | `mcp-server` | 注册分组。 |
| `spring.ai.alibaba.mcp.nacos.register.service-name` | String | `custom-mcp-server` | 注册服务名。 |
| `spring.ai.mcp.server.enabled` | boolean | 示例 `true` | Spring AI MCP Server 开关。 |
| `spring.ai.mcp.server.{protocol,name,version,type}` | String | 示例 `STATELESS`、`service-ai-mcp`、`1.0.0`、`SYNC` | 协议、名称、版本与执行类型。 |
| `spring.ai.mcp.server.instructions` | String | 示例“查询城市天气, 工单查询，工单创建。” | 返回给客户端的说明。 |
| `spring.ai.mcp.server.{resource,tool,prompt}-change-notification` | boolean | 示例均为 `true` | 资源/工具/提示词变更通知。 |
| `spring.ai.mcp.server.annotation-scanner.enabled` | boolean | 示例 `true` | 是否扫描 `@McpTool`、`@McpResource` 等注解。 |
| `spring.ai.mcp.server.streamable-http.{mcp-endpoint,keep-alive-interval}` | String/Duration | 示例 `/mcp`、`20s` | Streamable HTTP 端点与保活间隔。 |
| `spring.ai.mcp.server.modern.{mcp-endpoint,keep-alive-interval,request-state-secret,subscriptions}` | String/Duration/boolean | 见 MODERN 示例 | `MODERN` 协议配置；示例强调多实例需共享 `request-state-secret`。 |
| `spring.ai.mcp.server.protocol` | String | 示例 `STATELESS`；另有 `MODERN` 示例 | 协议模式，MODERN 示例注明仅支持 SYNC。 |
| `spring.datasource.*` / `spring.jpa.*` / `spring.data.redis.*` | Object | 以 Nacos 为准 | 通过 common 配置导入；本模块源码未直接使用数据库或 Redis，主要用于启动器公共能力。 |
| `tutorials4j.toolkit.security.sa-token.*` | Object | 以 Nacos 为准 | 由 `assembly-resource-service-starter` 提供；`security.yaml` 示例启用 `logging`、`sameToken` 等策略。 |

## 快速开始

### 启动方式与前置条件

前置条件：JDK 21、Nacos（服务发现与 MCP 注册）；若启用 Sa-Token 的 Redis 会话/过滤策略，需要 Redis。工单数据无需数据库，MCP 端点由 Spring AI MCP Server 自动配置。

```bash
# 仓库根目录，Windows 使用 mvnw.cmd
./mvnw -pl service/service-ai-mcp -am spring-boot:run
```

### 最简配置

```yaml
server:
  port: 9805
  shutdown: graceful

spring:
  application:
    name: service-ai-mcp
  config:
    import:
      - optional:nacos:environment.yaml?group=common
      - optional:nacos:base.yaml?group=common
      - optional:nacos:management.yaml?group=common
      - optional:nacos:logger.yaml?group=common
      - optional:nacos:datasource.yaml?group=common
      - optional:nacos:jpa.yaml?group=common
      - optional:nacos:redis.yaml?group=common
      - optional:nacos:security.yaml?group=common
      - optional:nacos:${spring.application.name}.yaml?group=service
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
  ai:
    alibaba:
      mcp:
        nacos:
          server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
          namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
          username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
          password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
          register:
            enabled: true
            service-group: mcp-server
            service-name: custom-mcp-server
```

`spring.ai.mcp.server.*` 的示例值见 [service-ai-mcp.yaml](../../docs/nacos/service-ai-mcp.yaml) 与 [MODERN 示例](<../../docs/nacos/service-ai-mcp-2026-07-28(MODERN).yaml>)。

## 依赖关系

- 工程内：`assembly-resource-service-starter`（Web、Sa-Token、缓存、Nacos、监控、OpenFeign）。
- MCP：`spring-ai-starter-mcp-server-webmvc`（排除其 `mcp-core`）、显式 `io.modelcontextprotocol.sdk:mcp-core:2.2.0-M2`。
- 注册中心：`spring-ai-alibaba-starter-mcp-registry`。
- 版本：模块版本 `${revision}`；Spring AI 2.1.0、Spring AI Alibaba 2.1.0.1 由根 POM 管理。

## 注意事项与扩展

- 工具方法在 `SYNC` 模式下同步执行；`queryWeatherByCityDate` 的 `Thread.sleep(2000)` 会占用请求线程，生产环境应替换为带超时的真实调用。
- `TicketService` 的数据在 JVM 内存中，重启丢失、无并发一致性之外的持久化能力；`create` 的 ID 自增使用静态 `Long`，仅适合演示。
- 工具方法没有方法级鉴权注解，只记录 `SecurityUtils.getAccount()`；是否允许调用依赖 Sa-Token 过滤器与网关配置。不要假设 `create_ticket` 只有管理员可调用。
- 仓库示例 `protocol: STATELESS` 与 `streamable-http.mcp-endpoint: /mcp` 是当前服务端配置；`src/test/resources/streamable.http` 中的 `/api/mcp` 以及 `sse.http` 的 `/sse`、`/mcp/messages` 属于测试样例，实际端点以 Nacos 配置和 Spring AI MCP Server 启动日志为准。
- `MODERN` 示例注明当前仅支持 `SYNC`，并要求多实例共享 `request-state-secret`；仓库中的值是占位符，生产必须替换并保证所有实例一致。
- Nacos 示例同时存在普通服务发现注册（`spring.application.name=service-ai-mcp`）与 MCP 注册（`custom-mcp-server`），两者用途不同；客户端使用哪一个取决于其发现方式。
- `service-ai` 作为客户端时通过 `spring.ai.mcp.client.streamable-http.connections.weather-streamable` 连接本模块，并在请求中附加 Sa-Token Same-Token 与登录账号头，源码见 `SaTokenMcpSyncHttpClientRequestCustomizer`（位于 `service-ai`）。

## 相关文档

暂无。
