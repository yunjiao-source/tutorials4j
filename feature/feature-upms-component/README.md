# 统一权限组件模块

> `feature-upms-component`：在 UPMS 服务层之上提供认证校验、登录失败计数、认证事件监听/远程发布与 XXL-JOB 清理任务。

## 模块简介

`feature-upms-component` 是 UPMS 的运行时组件层，依赖 `feature-bus-event`、`feature-upms-service` 和 `toolkit-xxl-job`。它不定义新的业务数据模型，而是把服务层能力组合成可直接被认证流程调用的组件：`AuthComponent` 负责账号与密码校验，`LoginCounterComponent` 负责登录失败计数，`UpmsEventListenerComponent` 负责把本地认证事件落库并广播，`XxlJobComponent` 负责任务化清理过期认证历史。

模块通过 `ComponentUpmsFeatureAutoConfiguration` 自动扫描 `tutorials4j.feature.upms.component`，所以引入依赖后四个 `@Component` 会被注册；需要宿主具备 `PasswordEncoder`、`UpmsFeatureProperties`、`AuthHistoryService`、`BusProperties` 和 XXL-JOB 执行器等 Bean。

## 核心功能

- `AuthComponent.authenticate(UserModel, String)` 按顺序检查：用户状态是否为 `UserStatus.active`、账号是否过期、凭证是否过期、登录失败次数是否达到上限、密码是否匹配；密码错误时调用 `LoginCounterComponent.counting` 累加失败次数。
- 用户名或密码错误时抛出 `UpmsFeatureErrorCode.AUTH_FAIL`；登录失败次数达到上限时抛出 `TOO_MANY_LOGIN_FAIL`；状态非活动、账号或凭证过期也统一以 `AUTH_FAIL` 抛出。
- `LoginCounterComponent` 继承 `AbstractCounterCacheTemplate<String>`，以 `CacheType.redis` 和缓存名 `upms-login-fail-counter` 创建计数器；`check(key)` 在 `maxLoginFailCount` 为空或小于等于 0 时回退到常量 `DEFAULT_MAX_LOGIN_FAIL_COUNT`（5）。
- `UpmsEventListenerComponent` 以 `@Async`、`@EventListener` 监听本地 `AuthEvent`，先调用 `AuthHistoryService.createByAuthEvent` 保存认证历史，再构造 `AuthRemoteEvent` 并通过应用上下文发布；远程事件的 `originService` 来自 `BusProperties.getId()`。
- `XxlJobComponent.clearAuthHistoryExpiredData` 注册 `@XxlJob("clearAuthHistoryExpiredData")`，按 `clearAuthHistory` 配置循环调用 `AuthHistoryService.clearExpireData`，某轮返回 0 条时提前结束。
- `ComponentUpmsFeatureAutoConfiguration` 使用 `@AutoConfiguration` 与 `@ComponentScan` 自动注册上述组件，无额外配置属性或条件开关。
- 远程事件发布使用 `feature-core` 的 `AuthEvent` / `feature-bus-event` 的 `AuthRemoteEvent`，事件消费方通过 Spring Cloud Bus 接收，组件本身不定义接收器。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `component.AuthComponent` | 认证校验组件，校验账户状态、有效期、失败次数与密码 |
| `component.LoginCounterComponent` | Redis 登录失败计数器，读取 `maxLoginFailCount` 并提供 `check` |
| `component.UpmsEventListenerComponent` | 监听本地认证事件、记录认证历史并发布 `AuthRemoteEvent` |
| `component.XxlJobComponent` | XXL-JOB 任务 `clearAuthHistoryExpiredData`，清理过期认证历史 |
| `autoconfigure.ComponentUpmsFeatureAutoConfiguration` | 扫描 `tutorials4j.feature.upms.component` |
| `feature-bus-event` / `feature-upms-service` / `toolkit-xxl-job` | 模块依赖，分别提供远程事件、服务与定时任务执行器 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ComponentUpmsFeatureAutoConfiguration` | 模块依赖存在且 `AutoConfiguration.imports` 被加载；无 `@ConditionalOn*` | `@ComponentScan(basePackages = "tutorials4j.feature.upms.component")`，注册四个组件 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中仅注册：

```text
tutorials4j.feature.upms.autoconfigure.ComponentUpmsFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有配置开关和条件注解。可以通过 `spring.autoconfigure.exclude` 排除 `ComponentUpmsFeatureAutoConfiguration`，或移除依赖；排除后需要自行注册所需组件。XXL-JOB 执行器可通过 `tutorials4j.toolkit.xxl-job.executor.enabled` 控制，但执行器关闭后 `@XxlJob` 任务无法被调度。`UpmsFeatureProperties` 的 `maxLoginFailCount`、`clearAuthHistory.maxLoopCount` 可在 yaml 覆盖。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。它消费 `feature-core` 的 `UpmsFeatureProperties` 以及依赖模块的配置：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.feature.upms.max-login-fail-count` | `Integer` | `5` | `LoginCounterComponent.check` 使用的失败次数上限；为空或 `<=0` 时回退到源码常量 5 |
| `tutorials4j.feature.upms.clear-auth-history.max-loop-count` | `int` | `10` | `clearAuthHistoryExpiredData` 的循环上限；源码循环条件为 `i <= loopCount` |
| `tutorials4j.feature.upms.clear-auth-history.data-expired` | `Duration` | `90d` | 由 `AuthHistoryService.clearExpireData` 读取的过期阈值 |
| `tutorials4j.feature.upms.clear-auth-history.max-size-pre-loop` | `int` | `999` | 由 `AuthHistoryService.clearExpireData` 读取的每批数量 |
| `tutorials4j.toolkit.xxl-job.admin.addresses` | `String` | `http://127.0.0.1:8081` | XXL-JOB 调度中心地址，由 `toolkit-xxl-job` 声明 |
| `tutorials4j.toolkit.xxl-job.executor.enabled` | `boolean` | `true` | XXL-JOB 执行器开关，由 `toolkit-xxl-job` 声明 |

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-upms-component</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
tutorials4j:
  feature:
    upms:
      max-login-fail-count: 5
      clear-auth-history:
        max-loop-count: 10
  toolkit:
    xxl-job:
      admin:
        addresses: http://127.0.0.1:8081
      executor:
        enabled: true
        appName: ${spring.application.name}
spring:
  cloud:
    bus:
      base-packages: tutorials4j.**.event.remote
```

`spring.cloud.bus.base-packages`、XXL-JOB 配置来自本工程 `docs/nacos/base.yaml`、`docs/nacos/xxl-job.yaml`。宿主还需要 JPA 实体/Repository 扫描、`PasswordEncoder`、Redis 缓存和 Spring Cloud Bus Binder。组件依赖 `feature-upms-service`，因此 `@EnableAsync`、`@EnableCaching` 会随服务自动配置生效。

`upms-login-fail-counter` 的 TTL 由缓存配置决定，本工程 `docs/nacos/cache.yaml` 中配置为 30 分钟；组件源码没有显式设置计数器过期时间。

## 依赖关系

```text
feature-bus-event ─┐
feature-upms-service ─┼─ feature-upms-component ── feature-upms-web ── service-uaa
toolkit-xxl-job ───┘
```

`feature-upms-component` 依赖 `feature-bus-event`、`feature-upms-service`、`toolkit-xxl-job`；`feature-upms-web` 依赖本模块；`service-uaa` 通过 `feature-upms-web` 和 `assembly-bus-amqp-starter` 接入认证与事件总线。

## 注意事项与扩展

- `UpmsEventListenerComponent` 是异步监听器，`@Async` 依赖上游 `@EnableAsync`；历史记录保存和远程事件发布在同一个方法中，认证历史保存失败时不会继续构造远程事件。
- 登录失败次数只有累加没有清零逻辑：`AuthComponent` 在密码错误时调用 `counting`，源码中未在登录成功时删除计数，也没有 `@CacheEvict`；重置依赖缓存 TTL。需要显式清零时应扩展认证流程。
- `XxlJobComponent` 的循环条件为 `for (int i = 0; i <= loopCount; i++)`，实际最多执行 `maxLoopCount + 1` 轮；每轮调用 `AuthHistoryService.clearExpireData`，返回 0 时提前退出。
- `AuthComponent` 开头的 `Assert.hasText("userModel", ...)`、`Assert.hasText("password", ...)` 传入的是字面量而非入参变量，不会真正校验空参数；调用方仍需确保参数非空。
- `@XxlJob` 只声明任务处理器，不会自行触发；需要在 XXL-JOB 调度中心配置 `clearAuthHistoryExpiredData` 任务，并确保执行器已注册。
- 远程事件发布依赖总线配置；`BusProperties` 与 Binder 不完整时本地认证流程可能不受影响或无法广播，需按宿主情况验证。
- 组件使用 `UpmsFeatureProperties`，其 Bean 由 `feature-upms-service` 自动配置注册；如果排除服务自动配置，需要自行启用该配置类。
- 扩展方向：自定义登录失败策略可继承 `AbstractCounterCacheTemplate` 或替换 `LoginCounterComponent`；自定义认证校验可在调用 `AuthComponent` 前后增加逻辑；清理任务的循环数与批量大小由 `clearAuthHistory` 配置控制。

## 相关文档

- [013-缓存模块-基于 Redis 的计数器缓存模板设计——AbstractCounterCacheTemplate 技术解析](../../docs/blog/013.md)
- [066-调度模块-基于 Spring Boot 的分布式定时任务框架集成：PowerJob 与 XXL-JOB 自动配置解析](../../docs/blog/066.md)
