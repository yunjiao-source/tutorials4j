# 消息总线工具包

> 为 Spring Cloud Bus 提供远程事件基类与事件扫描自动装配的消息工具包（`toolkit-bus`）。

## 模块简介

本模块把 Spring Cloud Bus 远程事件的使用收敛为两部分：公共基类 `BaseRemoteEvent` 和自动注册的事件扫描配置。业务模块继承 `BaseRemoteEvent` 后，只需把基类中的 `data`、`publisher` 填入业务内容，即可随总线广播到其他服务；接收端通过 `spring.cloud.bus.base-packages` 指定的包范围完成事件类型扫描与反序列化。

模块位于 `toolkit` 聚合下，依赖 `toolkit-json` 与 `spring-cloud-bus`，并将 AMQP、Kafka、NATS 三种传输实现作为 optional 依赖提供。它本身不绑定具体传输，真正运行时还需要一个 Binder（仓库中由 `assembly-bus-amqp-starter` 统一引入 AMQP 实现）。

典型场景：服务间广播认证事件、配置变更事件、缓存失效事件等；需要携带发布者与 JSON 业务载荷、且要求事件类型可被其他服务识别的场景。

## 核心功能

- `BaseRemoteEvent` 继承 `RemoteApplicationEvent`，增加 `data` 与 `publisher` 两个字符串字段。
- 提供无参构造器，供 Spring Cloud Bus/Jackson 反序列化远程事件时使用。
- `toString()` 输出事件 ID、来源服务、目标服务、发布者与数据，便于日志排查。
- `BusToolkitAutoConfiguration` 通过 `@RemoteApplicationEventScan(basePackages = "${spring.cloud.bus.base-packages}")` 扫描并注册远程事件类型。
- 自动配置类在 `AutoConfiguration.imports` 中登记，随 `spring-cloud-bus` 一起生效。
- 依赖层同时准备了 AMQP、Kafka、NATS Binder 的可选依赖，业务方按需引入。
- 与 `toolkit-json` 配合，可在事件子类中用统一 JSON 工具序列化业务对象到 `data`。
- 仓库中已有落地示例：`feature-bus-event` 的 `AuthRemoteEvent` 继承本模块基类，并将本地认证事件序列化后携带发布者。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.bus.event.BaseRemoteEvent` | 远程事件基类，携带 `data`、`publisher` |
| `...event` | 远程事件相关类型所在包 |
| `tutorials4j.toolkit.bus.autoconfigure.BusToolkitAutoConfiguration` | 触发远程事件扫描的自动配置类 |
| `src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 自动配置注册清单 |
| `pom.xml` | 声明 `spring-cloud-bus` 与可选 Binder 依赖 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `BusToolkitAutoConfiguration` | 无 `@ConditionalOn*` 条件；类路径存在 `spring-cloud-bus`（本模块强依赖） | 通过 `@RemoteApplicationEventScan` 扫描 `${spring.cloud.bus.base-packages}` 下的远程事件类型 |

该自动配置类自身未标注 `@AutoConfiguration`，而是通过 imports 清单登记；它没有 `@Bean` 方法，作用全部来自 `@RemoteApplicationEventScan` 的导入。

### 自动配置注册

`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中登记：

```text
tutorials4j.toolkit.bus.autoconfigure.BusToolkitAutoConfiguration
```

`spring.cloud.bus.base-packages` 是扫描范围的关键属性，不是默认提供的值。仓库公共配置 `docs/nacos/base.yaml` 设置为 `tutorials4j.**.event.remote`，业务方必须按自身事件包名显式配置。

### 覆盖与关闭

- 本模块没有自有 `@ConditionalOnProperty`、`@ConditionalOnMissingBean` 或开关属性。
- 需要关闭时可通过 `spring.autoconfigure.exclude` 排除 `tutorials4j.toolkit.bus.autoconfigure.BusToolkitAutoConfiguration`。
- `spring.cloud.bus.enabled` 是 Spring Cloud Bus 自身的开关，不是本模块定义的开关；本模块类没有条件注解，关闭总线基础设施并不等于移除该类。
- 远程事件子类必须落在 `spring.cloud.bus.base-packages` 的扫描范围内，否则接收端无法识别该事件类型。
- 业务可新增 `BaseRemoteEvent` 子类作为扩展，无需修改本模块。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value`；唯一直接消费的属性是 `@RemoteApplicationEventScan` 中的占位符。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.cloud.bus.base-packages` | `String` | 无（需显式配置） | 远程事件扫描包，支持 `**` 通配；被 `BusToolkitAutoConfiguration` 的注解读取 |

其他 `spring.cloud.bus.*`（如 `id`、`enabled`、`trace.enabled`）由 Spring Cloud Bus 自身使用，本模块不改写也不定义默认值。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-bus</artifactId>
    <version>${revision}</version>
</dependency>
```

本模块的核心依赖不包含具体 Binder；需要广播能力时，再引入 `spring-cloud-starter-bus-amqp`、`spring-cloud-starter-bus-kafka` 或 NATS Binder，或直接使用 `assembly-bus-amqp-starter`。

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
```

若使用 AMQP 传输，还需配置 RabbitMQ：

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

## 依赖关系

| 依赖 | 作用 |
| --- | --- |
| `toolkit-json` | 业务事件载荷的 JSON 序列化/反序列化工具 |
| `spring-cloud-bus` | 远程事件模型、总线基础设施与事件扫描注解 |
| `spring-cloud-starter-bus-amqp`（optional） | RabbitMQ/AMQP 传输 |
| `spring-cloud-starter-bus-kafka`（optional） | Kafka 传输 |
| `io.nats:nats-spring-cloud-stream-binder`（optional） | NATS 传输 |

使用 AMQP 启动器时，`feature-bus-event` 等业务模块会通过 `toolkit-bus` 获得 `BaseRemoteEvent`，再配合 `toolkit-json` 填充事件数据。

## 注意事项与扩展

- `BaseRemoteEvent` 子类必须提供无参构造器，否则反序列化会失败；同时应保证事件类型位于扫描包内。
- `data`、`publisher` 都是字符串；业务对象需要自行序列化，仓库示例使用 `JacksonUtils.instance.toJson(...)` 写入 `data`。
- 事件目标服务由 `RemoteApplicationEvent` 的 `Destination` 决定，示例 `AuthRemoteEvent` 使用 `DEFAULT_DESTINATION_FACTORY.getDestination(null)` 广播；定向投递时需自行构造目标。
- 模块不提供传输层：没有引入任何 Binder 时，Spring Cloud Bus 无法启动消息通信；推荐通过 `assembly-bus-amqp-starter` 引入 AMQP 实现。
- 本模块未对远程事件做额外鉴权或签名，安全边界依赖 RabbitMQ/Kafka 的认证与网络隔离。
- 如需扩展事件字段，可继承 `BaseRemoteEvent` 并补充业务字段；字段需可被 Jackson 序列化。

## 相关文档

暂无
