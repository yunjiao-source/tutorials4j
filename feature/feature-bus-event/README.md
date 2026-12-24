# 功能事件模块

> `feature-bus-event`：把本地认证事件 `AuthEvent` 包装为 Spring Cloud Bus 远程事件，供其他服务监听认证结果。

## 模块简介

`feature-bus-event` 只定义一个类 `AuthRemoteEvent`，没有 Controller、Service、Repository，也没有自己的自动配置与资源文件。它位于 `feature-core` 与 `toolkit-bus` 之上：`AuthEvent` 提供事件字段，`toolkit-bus` 的 `BaseRemoteEvent` 提供 Spring Cloud Bus 的远程事件基类能力。

该模块解决的是认证结果的跨服务广播：认证服务在本地发布 `AuthEvent` 后，由 `UpmsEventListenerComponent` 记录认证历史，再构造 `AuthRemoteEvent` 发布到事件总线；其他服务例如 `service-test` 通过 `@EventListener(AuthRemoteEvent)` 接收并反序列化 `getData()`。模块本身不负责发送，也不负责监听，只定义远程事件载体。

## 核心功能

- `AuthRemoteEvent` 继承 `BaseRemoteEvent`（`toolkit-bus`），后者继承 Spring Cloud Bus 的 `RemoteApplicationEvent`，因此可被 Spring Cloud Bus 传输。
- 提供无参构造方法，供 Spring/Jackson 反序列化远程事件时使用。
- 提供 `AuthRemoteEvent(Object source, String originService, AuthEvent event)` 构造方法：在构造阶段立即用 `JacksonUtils.instance.toJson(event)` 把本地事件写成字符串 `data`。
- 事件目标通过 `DEFAULT_DESTINATION_FACTORY.getDestination(null)` 创建，即 destination 为 `null`，用于向总线广播，而不是定向到某个服务实例。
- 事件发布者通过 `SecurityUtils.getAccount()` 写入 `publisher` 字段；无登录上下文时该值可能为 `null`。
- 继承字段 `data`、`publisher` 由 `BaseRemoteEvent` 提供；模块没有为事件注册 Bean，也没有 `@Component` 或 `@AutoConfiguration`。
- 与本地事件的衔接点：`AuthEvent` 的 `status`、`userId`、`username` 等字段被序列化进 `data`，接收端需要自行反序列化为 `AuthEvent`。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.feature.bus.event.remote.AuthRemoteEvent` | 认证远程事件，构造时序列化 `AuthEvent`，并设置来源服务与事件发布者 |
| `tutorials4j.toolkit.bus.event.BaseRemoteEvent` | 父类，提供 `data`、`publisher` 字段及 `RemoteApplicationEvent` 的 `originService`、`destinationService` 等能力 |
| `tutorials4j.feature.core.event.local.AuthEvent` | 被序列化进 `data` 的本地认证事件，来自 `feature-core` |
| `src/main/resources` | 无资源文件，没有 `AutoConfiguration.imports`、`spring.factories` 或 Mapper XML |

## 自动配置

### 自动配置类

本模块没有 `@AutoConfiguration` 类。真正参与运行的是依赖模块 `toolkit-bus` 的 `BusToolkitAutoConfiguration`：它使用 `@RemoteApplicationEventScan(basePackages = "${spring.cloud.bus.base-packages}")` 扫描远程事件类型，并把 `BaseRemoteEvent` 及其子类接入 Spring Cloud Bus 的序列化体系。

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| （本模块无） | — | — |
| `tutorials4j.toolkit.bus.autoconfigure.BusToolkitAutoConfiguration` | 引入 `toolkit-bus` 且其 `AutoConfiguration.imports` 被加载 | 按 `spring.cloud.bus.base-packages` 扫描 `RemoteApplicationEvent` 子类 |

### 自动配置注册

本模块的 `src/main/resources` 下不存在 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。`toolkit-bus` 自身注册了 `BusToolkitAutoConfiguration`，但它不在本模块内。

### 覆盖与关闭

本模块没有自定义开关。远程事件能否发送取决于宿主是否具备 Spring Cloud Bus 及可用的 Binder（例如 `spring-cloud-starter-bus-amqp`、`spring-cloud-starter-bus-kafka` 或本工程的 `assembly-bus-amqp-starter`）。`spring.cloud.bus.enabled` 可关闭总线；`spring.cloud.bus.base-packages` 必须覆盖 `tutorials4j.**.event.remote`，否则 `AuthRemoteEvent` 可能不会被扫描为远程事件类型。`toolkit-bus` 只把 AMQP、Kafka、NATS Binder 声明为 `optional` 依赖，宿主必须自行引入其中一种。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value`，因此没有自有配置项。运行期使用 Spring Cloud Bus 的标准属性：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| （本模块自有配置项） | — | — | 无 |
| `spring.cloud.bus.id` | `String` | Spring Cloud Bus 默认值 | 总线实例标识，本工程配置为 `${spring.application.name}:${server.port}:${random.value}` |
| `spring.cloud.bus.base-packages` | `String` | Spring Cloud Bus 默认值 | 远程事件扫描包，本工程配置为 `tutorials4j.**.event.remote` |
| `spring.cloud.bus.enabled` | `Boolean` | Spring Cloud Bus 默认值 | 总线总开关 |

`spring.cloud.bus.base-packages`、`spring.cloud.bus.id`、`spring.cloud.bus.enabled` 均由 Spring Cloud Bus 定义，不是本模块的 `@ConfigurationProperties`。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-bus-event</artifactId>
  <version>${revision}</version>
</dependency>
```

只需要作为事件载荷时无需额外 Binder；要通过总线广播，还需引入 Spring Cloud Bus Binder 或本工程的 `assembly-bus-amqp-starter`。

### 最简配置

```yaml
spring:
  application:
    name: service-test
  cloud:
    bus:
      id: ${spring.application.name}:${server.port}:${random.value}
      base-packages: tutorials4j.**.event.remote
      enabled: true
      trace:
        enabled: true
    stream:
      bindings:
        springCloudBusInput:
          destination: springCloudBus
          group: ${spring.application.name}
        springCloudBusOutput:
          destination: springCloudBus
```

以上 `bus` 与 `stream.bindings` 取自本工程 `docs/nacos/base.yaml`。`base-packages` 必须匹配 `AuthRemoteEvent` 所在的 `tutorials4j.feature.**.event.remote` 包。

## 依赖关系

```text
feature-core ─┐
              ├─ feature-bus-event
toolkit-bus ──┘
                  ├─ feature-upms-component
                  └─ service-test（监听远程认证事件）
```

`feature-bus-event` 依赖 `feature-core` 与 `toolkit-bus`；`toolkit-bus` 依赖 `spring-cloud-bus`，并在 `optional` 中声明 AMQP、Kafka、NATS 的 Bus Binder。

## 注意事项与扩展

- 事件在构造时完成序列化，后续修改 `AuthEvent` 不会同步到已经创建的 `AuthRemoteEvent`；需要重新构造远程事件。
- `destination` 为 `null` 时是广播语义；若需要定向发送，应在本模块之外创建带明确 `Destination` 的远程事件。
- `publisher` 取当前登录账号，不等同于 `originService`；两者需要区分。
- 本模块没有监听器，也没有消费端反序列化逻辑。接收端可参考 `service-test` 的做法：注入 `AuthRemoteEvent` 后调用 `JacksonUtils.instance.toObject(event.getData(), AuthEvent.class)`。
- 如果没有引入 Spring Cloud Bus Binder，`AuthRemoteEvent` 仍可作为普通 Spring 事件被同进程监听，但无法跨服务传输。
- 新增远程事件时，需要让事件类位于 `spring.cloud.bus.base-packages` 覆盖的包内，并继承 `BaseRemoteEvent` 或 `RemoteApplicationEvent`。

## 相关文档

暂无。
