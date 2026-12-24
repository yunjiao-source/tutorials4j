# Service 微服务模块

> 可独立启动的 Spring Boot 微服务集合：以 `assembly-*` 启动器为底座，组合 `feature-*` 业务能力，通过 Nacos 完成服务发现与配置管理。

## 模块定位

`service` 是可执行应用层。每个服务只包含启动类、少量服务级配置与装配代码，业务实现在 `feature-*`，基础设施能力来自 `toolkit-*` 与 `assembly-*`。

| 服务 | 端口 | 职责 | 文档 |
| --- | --- | --- | --- |
| service-gateway | 9801 | Spring Cloud Gateway 统一入口：路由转发、Sa-Token 鉴权、Sentinel 限流、请求头附加 | [README](./service-gateway/README.md) |
| service-uaa | 9802 | 统一认证授权：Sa-Token OAuth2 登录授权、用户/权限 Web 接口、IP 归属地 | [README](./service-uaa/README.md) |
| service-system | 9803 | 系统管理：基础功能（公司、配置、字典）Web 接口 | [README](./service-system/README.md) |
| service-ai | 9804 | AI 对话与 Agent：多模型 ChatClient、会话记忆、工具调用、流式输出 | [README](./service-ai/README.md) |
| service-ai-mcp | 9805 | MCP 服务端：把天气、工单等工具暴露为 MCP Tool | [README](./service-ai-mcp/README.md) |
| service-ai-rag | 9806 | RAG 检索增强：文档读取/切分、向量库、ES、Neo4j 图谱与检索链路 | [README](./service-ai-rag/README.md) |
| service-oss | 9807 | 对象存储服务：文件上传、下载、查询与记录持久化 | [README](./service-oss/README.md) |
| service-test | 9899 | 联调示例服务：验证 HTTP Interface、Bus 事件、对象存储等跨服务能力 | [README](./service-test/README.md) |

## 公共约定

### 配置加载

所有服务在 `application.yml` 中通过 `spring.config.import` 按顺序导入 Nacos 配置（均为 `optional:`，本地无 Nacos 时不会阻断启动）：

```yaml
spring:
  config:
    import:
      - optional:nacos:environment.yaml?group=common
      - optional:nacos:base.yaml?group=common
      - optional:nacos:management.yaml?group=common
      - optional:nacos:logger.yaml?group=common
      - optional:nacos:datasource.yaml?group=common
      - optional:nacos:jpa.yaml?group=common
      - optional:nacos:redis.yaml?group=common
      - optional:nacos:mq.yaml?group=common
      - optional:nacos:cache.yaml?group=common
      - optional:nacos:security.yaml?group=common
      - optional:nacos:${spring.application.name}.yaml?group=service
```

实际导出的文件因服务而异（例如 `service-oss` 不导入 `mq`/`security`，`service-ai` 不导入 `mq`/`cache`/`security`），以各服务 `application.yml` 为准。`docs/nacos` 存放了公共配置与各服务配置示例（如 `base.yaml`、`datasource.yaml`、`service-oss.yaml` 以及 Sentinel 规则），可作为搭建配置中心的起点。

### Nacos 连接参数

服务发现默认连接本地 Nacos，可用环境变量统一覆盖：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `TUTORIALS4J_NACOS_ADDR` | `127.0.0.1:8848` | Nacos 服务地址 |
| `TUTORIALS4J_NACOS_NAMESPACE` | `public` | 命名空间 |
| `TUTORIALS4J_NACOS_USERNAME` | `nacos` | Nacos 用户名 |
| `TUTORIALS4J_NACOS_PASSWORD` | `nacos` | Nacos 密码 |

### 构建与启动

```bash
# 在仓库根目录构建（父工程默认 skipTests=true）
./mvnw clean package

# 启动单个服务（同时构建它依赖的模块）
./mvnw -pl service/service-uaa -am spring-boot:run
```

服务启动依赖的外部中间件（MySQL、Redis、RabbitMQ、Nacos、向量库等）由 Nacos 中的 `datasource.yaml`、`redis.yaml`、`mq.yaml` 等配置文件提供，部署前需准备相应环境。

## 依赖关系

```text
service-*
├── assembly-resource-service-starter（Web、安全、缓存、监控、Nacos、OpenFeign）
├── assembly-bus-amqp-starter（按需：配置刷新与远程事件）
└── feature-*-web / feature-*-api / toolkit-*（按业务需要）
```

## 相关文档

- [088-OAuth模块-认证核心框架架构解析](../docs/blog/088.md)
- [086-对象存储模块-基于Spring Boot的文件存储模块监控设计与实现](../docs/blog/086.md)
- [083-消息模块-Spring Cloud Stream 多中间件适配实战](../docs/blog/083.md)
- [084-消息模块-深入 Spring Cloud Stream 配置](../docs/blog/084.md)
