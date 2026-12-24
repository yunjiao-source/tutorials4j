# 消息总线 AMQP 启动器

> 聚合 Spring Cloud Bus 远程事件与 RabbitMQ/AMQP 传输的消息总线启动器（`assembly-bus-amqp-starter`）。

## 模块简介

本模块是纯聚合型 Starter，没有自有 Java 源码、资源文件或自动配置类。它把 `toolkit-bus` 的远程事件能力与 `spring-cloud-starter-bus-amqp` 的 AMQP 传输能力组合在一起，使服务只需引入一个依赖即可具备“远程事件定义 + RabbitMQ 广播”的完整总线能力。

模块位于 `assembly` 聚合下，被 `service-gateway`、`service-uaa`、`service-system`、`service-test` 等服务使用。`toolkit-bus` 提供 `BaseRemoteEvent` 与事件扫描自动配置，Spring Cloud Bus 提供总线消息格式、事件广播与端点支持，RabbitMQ Binder 提供实际传输。

适用场景：多服务之间广播配置变更、认证事件、缓存失效等消息；需要统一使用 RabbitMQ 作为消息总线的微服务集群；希望业务方只关心事件类型而不关心总线基础设施。

## 核心功能

- 通过 `toolkit-bus` 引入 `BaseRemoteEvent` 远程事件基类。
- 通过 `toolkit-bus` 自动扫描 `spring.cloud.bus.base-packages` 指定包下的远程事件类型。
- 通过 `spring-cloud-starter-bus-amqp` 提供 Spring Cloud Bus 的 AMQP 传输实现。
- 引入 RabbitMQ Binder，监听/发送 `springCloudBus` 目的地。
- 支持 Spring Cloud Bus 标准的总线广播机制与 Actuator 总线端点（端点需工程具备 Actuator）。
- 移除业务方分别维护总线核心依赖与 AMQP Binder 的重复配置。

## 核心类与目录

本模块没有 Java 源码与 `META-INF/spring/...AutoConfiguration.imports`，能力由下列依赖聚合而来。

| 依赖 | 作用 |
| --- | --- |
| `toolkit-bus` | `BaseRemoteEvent` 与 `BusToolkitAutoConfiguration`（远程事件扫描） |
| `spring-cloud-starter-bus-amqp` | Spring Cloud Bus 与 RabbitMQ/AMQP 传输 |

## 自动配置

### 自动配置类

本模块没有自有自动配置类。自动配置由以下传递依赖提供：

| 提供方 | 自动配置/能力 |
| --- | --- |
| `toolkit-bus` | `BusToolkitAutoConfiguration`：`@RemoteApplicationEventScan(basePackages = "${spring.cloud.bus.base-packages}")` |
| `spring-cloud-starter-bus-amqp` | Spring Cloud Bus 自动配置、RabbitMQ Binder 与 Spring Cloud Stream 相关自动配置 |

### 自动配置注册

本模块没有自有 `src/main/resources`，不存在 imports 清单。`BusToolkitAutoConfiguration` 的注册来自 `toolkit-bus` jar 内的 imports 清单；Spring Cloud Bus 与 RabbitMQ Binder 的自动装配由各自启动器 jar 提供。

### 覆盖与关闭

- 本模块无自有开关。关闭总线可使用 Spring Cloud Bus 的 `spring.cloud.bus.enabled=false`。
- 关闭远程事件扫描可排除 `tutorials4j.toolkit.bus.autoconfigure.BusToolkitAutoConfiguration`；关闭后 `BaseRemoteEvent` 子类将无法在接收端完成类型扫描。
- 使用其他传输（Kafka/NATS）时，不应引入本启动器，应直接依赖 `toolkit-bus` 与对应 Binder。
- RabbitMQ 的开关与连接参数由 Spring Boot/RabbitMQ 标准属性控制。

## 配置项

本模块无自有 `@ConfigurationProperties`。以下为依赖组件的标准配置，仓库示例见 [base.yaml](../../docs/nacos/base.yaml) 与 [mq.yaml](../../docs/nacos/mq.yaml)。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.application.name` | `String` | 无（建议必填） | 应用名，参与总线 ID 与消息分组 |
| `spring.cloud.bus.id` | `String` | 组件默认 | 总线实例 ID；仓库示例为 `${spring.application.name}:${server.port}:${random.value}` |
| `spring.cloud.bus.base-packages` | `String` | 无（需显式配置） | 远程事件扫描包；仓库示例为 `tutorials4j.**.event.remote` |
| `spring.cloud.bus.enabled` | `boolean` | 组件默认 | 是否启用 Spring Cloud Bus |
| `spring.cloud.bus.trace.enabled` | `boolean` | 组件默认 | 是否追踪总线事件 |
| `spring.cloud.stream.bindings.springCloudBusInput.destination` | `String` | 组件默认 | 总线输入目的地；仓库示例为 `springCloudBus` |
| `spring.cloud.stream.bindings.springCloudBusInput.group` | `String` | 组件默认 | 总线输入消费组；仓库示例为 `${spring.application.name}` |
| `spring.cloud.stream.bindings.springCloudBusOutput.destination` | `String` | 组件默认 | 总线输出目的地；仓库示例为 `springCloudBus` |
| `spring.rabbitmq.host` | `String` | 组件默认 | RabbitMQ 主机 |
| `spring.rabbitmq.port` | `int` | 组件默认 | RabbitMQ 端口 |
| `spring.rabbitmq.username` / `password` | `String` | 组件默认 | RabbitMQ 认证信息 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.assembly</groupId>
    <artifactId>assembly-bus-amqp-starter</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
spring:
  application:
    name: service-demo
  cloud:
    bus:
      id: ${spring.application.name}:${server.port:8080}
      base-packages: tutorials4j.**.event.remote
      enabled: true
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

仓库中还显式配置了 Spring Cloud Stream 总线绑定，可参考：

```yaml
spring:
  cloud:
    stream:
      bindings:
        springCloudBusInput:
          destination: springCloudBus
          group: ${spring.application.name}
        springCloudBusOutput:
          destination: springCloudBus
```

## 依赖关系

- 工程内模块：`toolkit-bus`（传递引入 `toolkit-json`）。
- 第三方库：`spring-cloud-starter-bus-amqp`（包含 Spring Cloud Bus 与 RabbitMQ Binder）、`spring-cloud-bus`、`toolkit-json`。
- 版本由根 POM 的 Spring Cloud 依赖管理统一控制。

## 注意事项与扩展

- 本启动器只提供 AMQP 传输；需要 Kafka 或 NATS 时，请直接依赖 `toolkit-bus` 并加入相应 Binder。
- 本启动器自身不包含 `spring-boot-starter-actuator`；如需 Spring Cloud Bus 的 Actuator 端点，请与 `assembly-resource-service-starter` 一起使用或单独引入 Actuator。
- `spring.cloud.bus.base-packages` 是远程事件能被识别的必要条件，事件子类必须位于扫描范围内。
- 远程事件子类需提供无参构造器，并可在 `BaseRemoteEvent` 的 `data`、`publisher` 字段中携带业务内容。
- Spring Cloud Bus 默认不提供事件级鉴权，安全边界依赖 RabbitMQ 的认证、权限与网络隔离。
- 本模块不引入 Nacos；在微服务工程中通常与 `assembly-resource-service-starter` 组合使用。

## 相关文档

暂无
