# Assembly 集成模块

> 面向微服务的「启动器（Starter）」聚合层：把一组 toolkit 能力与 Spring Cloud 组件打包成开箱即用的依赖集合。

## 模块定位

`assembly` 不含业务代码，只做**依赖编排**。`service-*` 微服务通过引入一个 starter 即可获得统一的 Web、安全、缓存、监控、注册配置中心与消息总线能力，避免在每个服务中重复维护一长串依赖和版本。

| 模块 | 面向场景 | 说明 | 文档 |
| --- | --- | --- | --- |
| assembly-resource-service-starter | 业务资源微服务 | WebMVC + 安全 + 缓存 + OpenAPI + Actuator/Prometheus + Nacos + OpenFeign | [README](./assembly-resource-service-starter/README.md) |
| assembly-bus-amqp-starter | 需要配置刷新的微服务 | Spring Cloud Bus + AMQP（RabbitMQ）+ toolkit-bus 远程事件 | [README](./assembly-bus-amqp-starter/README.md) |

## 组成说明

### assembly-resource-service-starter

聚合了以下能力：

- **Web**：`spring-boot-starter-web`、`toolkit-webmvc`、`toolkit-springdoc`；
- **安全**：`toolkit-sa-token`、`sa-token-spring-boot4-starter`、`sa-token-redis-template`、`commons-pool2`；
- **缓存**：`toolkit-cache-caffeine`、`toolkit-cache-redis`；
- **可观测性**：`spring-boot-starter-actuator`、`micrometer-registry-prometheus`、Brave 链路追踪桥；
- **微服务治理**：Nacos 服务发现与配置中心、OpenFeign 启动器（工程内远程客户端使用 Spring HTTP Interface）；
- **基础工具**：`toolkit-core`。

### assembly-bus-amqp-starter

聚合了 `toolkit-bus` 与 `spring-cloud-starter-bus-amqp`，用于通过 RabbitMQ 广播配置刷新、认证等远程事件。

## 使用约定

1. starter 只负责“引入依赖”，不包含自动配置类；所有自动配置由被聚合的 `toolkit-*` 模块通过各自的 `AutoConfiguration.imports` 提供；
2. starter 的配置项即其依赖组件的标准配置（如 `spring.datasource.*`、`spring.data.redis.*`、`spring.cloud.nacos.*`、`tutorials4j.toolkit.*`），详见各被聚合模块的 README；
3. 如果某个服务不需要某项能力，建议不引入该 starter，或排除对应依赖后按需单独引入 `toolkit-*` 模块。

## 依赖关系

```text
assembly-resource-service-starter
├── toolkit-core / toolkit-webmvc / toolkit-springdoc
├── toolkit-sa-token / toolkit-cache-caffeine / toolkit-cache-redis
├── sa-token-spring-boot4-starter / sa-token-redis-template
├── spring-boot-starter-web / spring-boot-starter-actuator
├── micrometer-registry-prometheus / Brave tracing
├── spring-cloud-starter-alibaba-nacos-discovery / nacos-config
└── spring-cloud-starter-openfeign

assembly-bus-amqp-starter
├── toolkit-bus
└── spring-cloud-starter-bus-amqp
```
