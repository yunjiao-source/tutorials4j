# 功能核心模块

> `feature-core`：功能模块共享的认证事件模型、服务分组常量与 UPMS 配置属性，不承载业务实现。

## 模块简介

`feature-core` 是整个 `feature/*` 功能域的最小公共内核，只依赖 `toolkit-core`。它不提供 Entity、Repository、Service、Controller，也不提供 Spring Boot 自动配置，因此更适合被其他功能模块以普通 Maven 依赖引入，而不是作为独立 Starter 使用。

模块内只有四类内容：本地认证事件 `AuthEvent`、认证状态枚举 `AuthStatus`、UPMS 配置属性 `UpmsFeatureProperties`，以及供 Spring HTTP Interface 注册使用的服务分组常量 `HttpServicesConsts`。这些类型被 `feature-bus-event`、`feature-upms-entity`、`feature-basic-entity` 等模块直接或间接复用，从而避免各功能模块重复定义事件协议和配置前缀。

适用场景是：需要发布/监听本地认证事件、需要以 `tutorials4j.feature.upms.*` 统一配置 UPMS 行为，或需要通过 `@ImportHttpServices` 为 `upms`、`basic`、`oss` 分组提供远程客户端声明。

## 核心功能

- 定义认证事件载荷 `AuthEvent`：包含 `userId`、`username`、`name`、`phoneNumber`、`email`、`ipAddress`、`region`、`platform`、`browser`、`status` 十个字段，使用 Lombok `@Data` 提供读写。
- 定义认证结果 `AuthStatus`：枚举值严格为 `logout`、`success`、`fail`，与认证历史中的 `authStatus` 字段共用。
- 定义 UPMS 配置模型 `UpmsFeatureProperties`：绑定前缀 `tutorials4j.feature.upms`，覆盖账号有效期、凭证有效期、登录失败次数上限与认证历史清理参数。
- 提供嵌套配置类 `ClearAuthHistoryOptions`：集中描述认证历史保留时长、单次任务循环次数与每轮批量大小。
- 提供服务分组常量 `HttpServicesConsts`：`GROUP_BASIC = "basic"`、`GROUP_UPMS = "upms"`、`GROUP_OSS = "oss"`，供各 `*ApiFeatureAutoConfiguration` 的 `@ImportHttpServices(group = ...)` 引用。
- 属性与事件均不依赖 Web/JPA，能够被 API、Entity、Service、Component 各层共同复用。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.feature.core.event.local.AuthEvent` | 本地认证事件，描述一次登录、退出或认证失败的用户、终端与结果信息 |
| `tutorials4j.feature.core.model.AuthStatus` | 认证结果枚举：`logout`、`success`、`fail` |
| `tutorials4j.feature.core.properties.UpmsFeatureProperties` | `@ConfigurationProperties(prefix = "tutorials4j.feature.upms")` 配置类 |
| `UpmsFeatureProperties.ClearAuthHistoryOptions` | 认证历史清理配置，作为 `clearAuthHistory` 嵌套属性 |
| `tutorials4j.feature.core.consts.HttpServicesConsts` | HTTP 服务分组常量接口，定义 `basic`、`upms`、`oss` |
| `src/main/resources` | 无任何资源文件，没有 `spring.factories`、`AutoConfiguration.imports`、Mapper XML 或 SQL |

## 自动配置

### 自动配置类

本模块没有 `@AutoConfiguration` 类，也没有通过 `@ComponentScan` 注册 Bean。

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| （无） | — | — |

### 自动配置注册

`src/main/resources` 下不存在 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，不存在 `META-INF/spring.factories`。将 `feature-core` 加入依赖不会自动注册 `UpmsFeatureProperties` 或任何组件。

### 覆盖与关闭

本模块没有可关闭的自动配置开关。`UpmsFeatureProperties` 的 Bean 由引入方决定：当前工程实际由 `feature-upms-service` 的 `ServiceUpmsFeatureAutoConfiguration` 通过 `@EnableConfigurationProperties({UpmsFeatureProperties.class})` 注册；若只引入 `feature-core`，需要宿主自行使用 `@EnableConfigurationProperties(UpmsFeatureProperties.class)` 或等价方式启用绑定。绑定后的值可直接通过 `application.yml`/Nacos 覆盖。

## 配置项

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.feature.upms.account-expire` | `Duration` | `90d`（`Duration.ofDays(90)`） | 用户账号默认有效期，`UserService.create` 在未显式指定 `accountExpireAt` 时用于计算账号过期时间 |
| `tutorials4j.feature.upms.credentials-expire` | `Duration` | `90d`（`Duration.ofDays(90)`） | 用户凭证默认有效期，未显式指定 `credentialsExpireAt` 时用于计算凭证过期时间 |
| `tutorials4j.feature.upms.max-login-fail-count` | `Integer` | `5` | 登录失败次数上限，`LoginCounterComponent` 在值大于 0 时优先使用该值 |
| `tutorials4j.feature.upms.clear-auth-history.data-expired` | `Duration` | `90d`（`Duration.ofDays(90)`） | 认证历史保留时长，超过该时长的数据会被清理 |
| `tutorials4j.feature.upms.clear-auth-history.max-loop-count` | `int` | `10` | 单次清理任务的最大循环次数 |
| `tutorials4j.feature.upms.clear-auth-history.max-size-pre-loop` | `int` | `999` | 每轮清理的最大数据条数，传给分页查询的页大小 |

配置项全部来自 `UpmsFeatureProperties` 及其内部类，源码中没有 `@Value`。`target/classes/META-INF/spring-configuration-metadata.json` 中的六项与源码一致。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-core</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块自身不需要 yaml；仅添加依赖不会创建任何自动配置 Bean。若要使用 `UpmsFeatureProperties`，需由宿主或 `feature-upms-service` 注册该配置类，示例覆盖值如下：

```yaml
tutorials4j:
  feature:
    upms:
      account-expire: 90d
      credentials-expire: 90d
      max-login-fail-count: 5
      clear-auth-history:
        data-expired: 90d
        max-loop-count: 10
        max-size-pre-loop: 999
```

`account-expire` 与 `credentials-expire` 使用 Spring Boot 的 `Duration` 绑定格式；`90d` 等价于 `Duration.ofDays(90)`。

## 依赖关系

本模块只依赖 `yunjiao-source.tutorials4j.toolkit:toolkit-core`（版本 `${revision}`）。在工程中的依赖层次为：

```text
toolkit-core
  └─ feature-core
       ├─ feature-bus-event
       ├─ feature-upms-entity
       └─ feature-basic-entity
```

`feature-upms-service`、`feature-basic-service` 通过 Entity 模块间接依赖本模块；`feature-upms-api`、`feature-basic-api` 通过各自 Entity 模块间接依赖本模块。

## 注意事项与扩展

- 本模块没有自动配置，也没有 `@Component`；`AuthEvent` 不会自动发布，必须由业务代码 `publishEvent`。
- `AuthEvent` 是可变 POJO，`@Data` 会生成 `equals`、`hashCode`、`toString`；作为异步事件或远程事件载荷时，使用前应确认发布后不会被原地修改。
- `AuthEvent` 未携带客户端 `clientId`、认证时间等字段，认证历史时间由 `AuthHistoryService` 在保存时调用 `Instant.now()` 生成。
- `AuthStatus` 的枚举名是小写形式，序列化为字符串时直接使用 `logout`、`success`、`fail`。
- `HttpServicesConsts` 只是分组名称常量，不包含任何 URL；各 API 模块通过 `@ImportHttpServices` 把分组与具体客户端类型关联。
- 若宿主只引入 `feature-core` 而不引入 `feature-upms-service`，务必自行启用 `UpmsFeatureProperties` 绑定，否则该配置类不会注册为 Bean。

## 相关文档

暂无。
