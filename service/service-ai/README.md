# AI 对话与 Agent 服务

> 聚合 Spring AI 多模型、会话、工具调用、MCP 客户端能力的 AI 应用服务，`artifactId` 为 `service-ai`（`yunjiao-source.tutorials4j.service`）。

## 模块简介

`service-ai` 是 `service` 聚合工程中的可执行 Spring Boot 服务，默认端口 `9804`。它基于 Spring AI 2.1.0 与 Spring AI Alibaba，统一封装 DashScope、DeepSeek、OpenAI、Ollama、Anthropic 五类 ChatModel，提供对话、流式输出、结构化输出、工具调用、会话与聊天记忆等能力。

模块通过 `ChatFacadeCache` 按“客户端名 + 模型类型”缓存 `ChatClient`，通过 `AIServiceProperties.defaultModelType` 选择默认模型；通过 `SessionService` 与会话 Advisor 实现多轮对话、历史查询、上下文压缩和过期清理；通过 `spring-ai-starter-mcp-client` 接入 MCP 工具。

它适合作为 Spring AI 能力示例与 Agent 原型服务：每个控制器对应一类用法（默认 system prompt、提示词模板、结构化输出、工具调用、记忆、流式、MCP），可直接通过 HTTP 端点验证；同时 `demo/order`、`demo/time` 展示了会话与工具结合的业务化写法。

## 核心功能

- 多模型 Chat 客户端：`ChatClientBuilderProvider` 按 `ModelType` 选择 builder；支持 `deepseek`、`openai`、`anthropic`、`ollama`、`dashscope`，默认值由 `tutorials4j.service.ai.default-model-type` 控制。
- 统一 `ChatFacade`：把 `ChatClient` 与底层 `ChatModel` 打包，`ChatFacadeCache` 提供 `getDefault`、`getOllama`、`getOpenai`、`getDashScope`、`getDeepSeek` 等入口，并支持 `ChatClientBuilderCustomizer`。
- 会话管理：`SessionOptService` 创建会话并绑定当前登录用户，`SessionQueryService` 查询历史，`AuthorizingSessionService` 做会话归属校验；会话 Advisor 配置了“超过 20 轮压缩、保留最近 10 轮”。
- 聊天记忆：`JdbcChatMemoryConfiguration` 与 `RedisChatMemoryConfiguration` 分别注册 `jdbcChatMemory`、`redisChatMemory`（窗口 20 条），`ChatMemoryProvider` 按 Bean 名取用。
- 工具调用：内置 `DateTimeTools`、`WeatherTools`、`WeatherTools1`、`DemoSearchTools`、`EmailTools`、`CustomerTools`，以及 `demo/order` 的 `OrderTools`、`demo/time` 的 `TimeTools`。
- 结构化输出：`StructuredOutputAiController` 覆盖 `entity`、泛型 `ParameterizedTypeReference`、`responseEntity`、`BeanOutputConverter`、`ListOutputConverter`、`MapOutputConverter` 与自定义 `LenientJsonOutputConverter`。
- 流式输出：`/stream/simple` 返回 SSE；`/tool/chatmodel/stream` 在 `Flux` 中聚合工具调用并继续推理；`/order/{sessionId}/ask` 使用 `SessionAdvisors` 流式回答。
- MCP 客户端：`ClientController` 列出全部 `McpSyncClient` 并调用工具，聊天时挂载 `SyncMcpToolCallbackProvider`；`DirectReturnMcpToolCallbackProvider` 提供可选的“直接返回”工具包装。
- 可观测性与 Advisor：`SimpleLoggerAdvisor` 默认开启，另有 `TokenUsageLoggingAdvisor`、`MyAuditingToolCallingAdvisor`、`ToolCallObservingAdvisor`、`ReReadingAdvisor` 及工具检索 `ToolSearchToolCallingAdvisor`。
- 多模态：`MultimodalityAiController` 通过 classpath 图片演示 DashScope 与 DeepSeek 多模态调用。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.service.ai.AiServiceApplication` | 启动类，`@SpringBootApplication` + `@EnableScheduling`（供会话清理任务使用）。 |
| `...ai.config.AIServiceConfiguration` | 绑定 `AIServiceProperties`；初始化 `DefaultChatFacadeUtils`；注册默认 `ChatFacade` 与五种模型的 builder。 |
| `...ai.config.AIServiceProperties` | 前缀 `tutorials4j.service.ai`，唯一字段 `defaultModelType`。 |
| `...ai.support.ChatFacadeCache` | 按名称和模型类型缓存 `ChatFacade`，线程安全且可注入 customizer。 |
| `...ai.support.ChatClientBuilderProvider` | 根据 `ModelType` 查找模型 builder，不支持时抛出 `IllegalStateException`。 |
| `...ai.support.ChatClientBuilderCreater` / `AbstractChatClientBuilder` | 统一创建并配置 `ChatClient.Builder`，应用 observation、tool-calling advisor 配置与 `SimpleLoggerAdvisor`。 |
| `...ai.util.DefaultChatFacadeUtils` | 静态单例工具，预置 jdbc/redis 记忆、默认 system、响应元数据、会话、会话+工具+审计、工具检索等 `ChatFacade`。 |
| `...ai.config.JdbcChatMemoryConfiguration` / `RedisChatMemoryConfiguration` | JDBC、Redis `ChatMemory` 装配（均 20 条消息）及 Redis 仓储兜底。 |
| `...ai.config.SessionServiceConfiguration` | 注册 `SessionServiceDecorator`，把 `SessionService` 包装为 `AuthorizingSessionService`。 |
| `...ai.session.SessionOptService` / `SessionQueryService` / `SessionCleanupJob` | 创建会话并在会话中对话、查询历史、每日 09:00 清理过期会话。 |
| `...ai.session.AuthorizingSessionService` | 读取会话时校验 `PRINCIPAL_NAME` 与当前账号一致。 |
| `...ai.advisors.*` | token 用量日志、工具调用审计、工具调用观察、重读等 Advisor。 |
| `...ai.tools.*` / `...ai.demo.*` | `@Tool` 工具、订单/时间演示、客户与邮件示例。 |
| `...ai.mcp.*` | MCP 客户端调用控制器、直接返回工具回调、Sa-Token 请求头定制器。 |
| `...ai.controller.*` | 默认 system、提示词、结构化输出、工具、记忆、响应元数据、会话、流式、多模态等 HTTP 端点。 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `AIServiceConfiguration`（普通 `@Configuration`，非 `@AutoConfiguration`） | 组件扫描；五个模型 builder 还分别受 `@ConditionalOnClass` 与实际 `ChatModel` Bean 可用性限制 | `@EnableConfigurationProperties(AIServiceProperties.class)`；`DefaultChatFacadeUtils`；默认 `ChatFacade`；Anthropic/DashScope/DeepSeek/Ollama/OpenAI 五个 `ChatClientBuilder`。 |
| `JdbcChatMemoryConfiguration` | 类路径存在 `JdbcChatMemoryRepository` | 注册名为 `jdbcChatMemory` 的 `MessageWindowChatMemory`，`maxMessages=20`。 |
| `RedisChatMemoryConfiguration` | 类路径存在 `RedisChatMemoryRepository` | `@ConditionalOnMissingBean` 注册 `RedisChatMemoryRepository`；注册 `redisChatMemory`，`maxMessages=20`。 |
| `SessionServiceConfiguration` | 组件扫描，无额外条件 | 注册 `SessionServiceDecorator` 为 `AuthorizingSessionService::new`。 |
| Spring AI 模型/记忆/会话/MCP 自动配置 | 由各 starter 在类路径且外部配置满足条件 | ChatModel、Embedding、ChatMemoryRepository、SessionService、MCP Client 等 Bean；具体类名与条件以对应 starter 为准。 |

### 自动配置注册

本模块 `src/main/resources` 下没有 `AutoConfiguration.imports`，也没有 `@AutoConfiguration`。`AiServiceApplication` 通过 `@SpringBootApplication` 扫描 `tutorials4j.service.ai`；`@EnableScheduling` 激活 `SessionCleanupJob`。

模型、JDBC/Redis 记忆仓储、JDBC 会话仓储和 MCP 客户端由 `spring-ai-starter-model-*`、`spring-ai-starter-model-session-jdbc`、`spring-ai-starter-mcp-client` 等依赖自动装配。`application.yml` 显式排除了 OpenAI 的音频语音、音频转写、图像三个自动配置。

### 覆盖与关闭

- 默认模型：修改 `tutorials4j.service.ai.default-model-type`（`deepseek`/`openai`/`anthropic`/`ollama`/`dashscope`）。
- 模型装配：引入或排除对应 Spring AI starter，或通过 `spring.autoconfigure.exclude` 排除具体自动配置；当前已排除 OpenAI audio/image 相关自动配置。
- 自定义客户端：通过 `ChatFacadeCache.getXxx(name, customizer)` 注册不同 system prompt、Advisor、工具与 options；同一名称+模型类型首次创建后复用，后续 customizer 不再生效。
- 记忆：Bean 名固定为 `jdbcChatMemory`、`redisChatMemory`；`ChatMemoryProvider` 找不到明确抛错。`RedisChatMemoryRepository` 有 `@ConditionalOnMissingBean`，其余记忆 Bean 未加该条件。
- 会话：`AuthorizingSessionService` 通过装饰器生效，未提供关闭开关；如不希望启用，需要排除 `SessionServiceConfiguration` 或替换 `SessionServiceDecorator`。
- MCP：通过 `spring.ai.mcp.client.enabled` 及连接配置控制；`mcp-servers.json` 未被 Java 代码读取，当前 Nacos 示例中的 `servers-configuration` 也是注释状态。

## 配置项

本模块自有属性只有 `AIServiceProperties.defaultModelType`。`PromptTemplateController` 与 `OrderController` 另有 `@Value("classpath:...")` 注入固定的提示词资源，不是外部可配置键。下表“示例”值来自 `docs/nacos/service-ai.yaml`。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.service.ai.default-model-type` | `ModelType` | `dashscope` | 默认模型；可选 `deepseek`、`openai`、`anthropic`、`ollama`、`dashscope`。 |
| `server.port` | int | `9804` | 服务端口。 |
| `server.shutdown` | String | `graceful` | 优雅停机。 |
| `spring.application.name` | String | `service-ai` | 服务名，用于 Nacos。 |
| `spring.autoconfigure.exclude` | List | 排除 `OpenAiAudioSpeechAutoConfiguration`、`OpenAiAudioTranscriptionAutoConfiguration`、`OpenAiImageAutoConfiguration` | 仅排除 OpenAI 音频/图像能力。 |
| `spring.config.import` | List | 见下文 | 导入 common 组环境、基础、监控、日志、数据源、JPA、Redis 及 `service-ai.yaml`；`mq`、`cache`、`security` 当前被注释。 |
| `spring.cloud.nacos.discovery.*` | String | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` 等 | Nacos 地址、命名空间、分组与认证，见 `application.yml`。 |
| `spring.ai.session.time-to-live` | Duration | 示例 `7d` | Spring AI 会话默认 TTL；`SessionCleanupJob` 使用该值判断过期。 |
| `spring.ai.session.allow-system-messages` | boolean | 示例 `false` | 是否允许模型自行决定 system message。 |
| `spring.ai.session.repository.jdbc.initialize-schema` | String | 示例 `always` | JDBC 会话仓储初始化策略；注释建议生产改由迁移工具管理。 |
| `spring.ai.session.repository.jdbc.indexed-attributes` | List | 示例 `parentSessionId` | 需要建立索引的 metadata 属性。 |
| `spring.ai.chat.memory.repository.jdbc.{platform,initialize-schema}` | String | 示例 `mysql`、`always` | JDBC 聊天记忆仓储。 |
| `spring.ai.chat.memory.repository.redis.*` | Object | 示例 TTL `10m`，连接取自 `env.redis.*` | Redis 聊天记忆仓储；host/port/database/username/password 为占位引用。 |
| `spring.ai.chat.client.observations.{log-prompt,log-completion}` | boolean | 示例均为 `true` | ChatClient 层提示词与回复的 observation 日志开关。 |
| `spring.ai.ollama.{base-url,chat.model}` | String | 示例 `http://192.168.3.174:11434`、`deepseek-r1:7b` | Ollama 模型配置。 |
| `spring.ai.openai.{api-key,base-url,chat.options.model}` | String | 示例 `${DS_API_KEY}`、`https://api.deepseek.com`、`deepseek-flash` | OpenAI 兼容协议配置（示例指向 DeepSeek）。 |
| `spring.ai.deepseek.{api-key,chat.model}` | String | 示例 `${DS_API_KEY}`、`deepseek-flash` | DeepSeek 官方 starter 配置。 |
| `spring.ai.dashscope.{api-key,chat.model}` | String | 示例 `${BL_API_KEY}`、`qwen4-max` | DashScope/Spring AI Alibaba 配置。 |
| `spring.ai.mcp.client.{enabled,name,version,request-timeout,initialized,type}` | boolean/String/Duration | 示例 `true`、`service-ai-mcp-client`、`1.0.0`、`60s`、`false`、`SYNC` | MCP 客户端基础配置。 |
| `spring.ai.mcp.client.streamable-http.connections.weather-streamable.{url,endpoint}` | String | 示例 `http://localhost:9805`、`mcp` | 通过 Streamable HTTP 连接 `service-ai-mcp` 的示例；stdio/sse 连接在示例中被注释。 |

## 快速开始

### 启动方式与前置条件

前置条件：JDK 21；按需准备 Nacos、MySQL（聊天记忆/JDBC 会话）、Redis，以及 Ollama 或对应的模型 API Key（示例使用环境变量 `DS_API_KEY`、`BL_API_KEY`）；使用 MCP 工具时还需启动 `service-ai-mcp` 或配置其他 MCP 服务。

```bash
# 仓库根目录，Windows 使用 mvnw.cmd
./mvnw -pl service/service-ai -am spring-boot:run
```

### 最简配置

```yaml
server:
  port: 9804
  shutdown: graceful

spring:
  application:
    name: service-ai
  autoconfigure:
    exclude:
      - org.springframework.ai.model.openai.autoconfigure.OpenAiAudioSpeechAutoConfiguration
      - org.springframework.ai.model.openai.autoconfigure.OpenAiAudioTranscriptionAutoConfiguration
      - org.springframework.ai.model.openai.autoconfigure.OpenAiImageAutoConfiguration
  config:
    import:
      - optional:nacos:environment.yaml?group=common
      - optional:nacos:base.yaml?group=common
      - optional:nacos:management.yaml?group=common
      - optional:nacos:logger.yaml?group=common
      - optional:nacos:datasource.yaml?group=common
      - optional:nacos:jpa.yaml?group=common
      - optional:nacos:redis.yaml?group=common
      - optional:nacos:${spring.application.name}.yaml?group=service
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
```

模型与 MCP 连接参数不在 `application.yml`，需在 Nacos 的 `service-ai.yaml` 提供；仓库示例见 [service-ai.yaml](../../docs/nacos/service-ai.yaml)。示例数据源地址、模型名和密钥均为演示值，实际以部署配置为准。

## 依赖关系

- 工程内：`assembly-resource-service-starter`（Web、Sa-Token、缓存、Nacos、监控等）。
- 模型：`spring-ai-starter-model-deepseek`、`spring-ai-starter-model-openai`、`spring-ai-starter-model-ollama`、`spring-ai-starter-model-anthropic`、`spring-ai-alibaba-starter-dashscope`。
- 会话/记忆/工具：`spring-ai-starter-model-chat-memory-repository-jdbc`、`spring-ai-starter-model-chat-memory-repository-redis`、`spring-ai-starter-model-session-jdbc`、`spring-ai-tool-search-advisor`。
- MCP：`spring-ai-starter-mcp-client`（排除其 `mcp-core`）、显式 `io.modelcontextprotocol.sdk:mcp-core:2.2.0`。
- 运行时：`mysql-connector-j`。
- 版本：模块版本 `${revision}`；Spring AI 2.1.0、Spring AI Alibaba 2.1.0.1 由根 POM 管理。

## 注意事项与扩展

- `DefaultChatFacadeUtils` 是静态单例，由 `AIServiceConfiguration` 注入依赖；在 Spring 容器外直接读取可能得到未初始化字段。
- `ChatFacadeCache` 的缓存键为 `客户端名 + 模型类型`，customizer 只对首次创建生效；同一名称下切换提示词/Advisor 需要换名称或自行清除缓存。
- `ChatMemoryProvider` 只接受名为 `jdbcChatMemory`、`redisChatMemory` 的 Bean，且两者上限固定 20 条；当前没有对应配置项。
- 会话归属由当前登录账号（`SecurityUtils.getAccount`）决定，`SessionOptService.createSession` 强制写入 `PRINCIPAL_NAME`；账号来源依赖网关/认证头，未在本模块配置 Spring Security。
- `SessionQueryService` 用 `Instant.now()` 填充历史消息时间，源码注释说明生产应从 `SessionEvent` 取真实时间戳；`SessionCleanupJob` 固定每天 09:00 清理。
- `EmailApprovalService` 的工具确认通过 `Scanner(System.in)` 读取 `y/n`，只适合本地演示；在服务端 HTTP 请求中使用会阻塞并等待标准输入。
- 流式工具示例在 `Flux.create` 中 `blockLast()` 并切到 `boundedElastic`；高并发场景需评估线程占用与背压。工具调用循环、`returnDirect` 处理见 `ToolAiController`。
- `MultimodalityAiController` 源码注释指出 `DeepSeekChatModel` 不支持图片 media；使用 DeepSeek 端点时可能只得到“看不到图片”的回答，DashScope 端点按模型能力而定。
- `DirectReturnMcpToolCallbackProvider` 未被 Spring 注册，`ClientController` 中仅保留注释用法；实际生效的是 `SyncMcpToolCallbackProvider`。
- 模型/MCP 的可用性取决于 Nacos 配置与依赖 starter，缺少 `ChatModel` 时对应 builder 方法返回 `null`；不要假设五种模型都会装配。

## 相关文档

暂无。
