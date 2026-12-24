# Redisson 分布式锁模块

> `toolkit-redisson`：基于 `RedissonClient` 提供阻塞锁、可重入锁两种锁服务，以及 `@RedissonBlockLockable`、`@RedissonReentrantLockable` 注解切面和任务运行器接口。

## 模块简介

`toolkit-redisson` 是 toolkit 缓存与并发体系中的分布式锁实现模块。它不注册缓存管理器，而是把 Redisson 的 `RLock` 封装为两种使用方式：面向"必须执行、允许阻塞"的阻塞锁服务，以及面向"可限时等待、可重入"的可重入锁服务。

模块依赖 `toolkit-aop` 与 `redisson-spring-boot-starter`。自动配置只要求容器中存在 `RedissonClient`，再向两个静态锁服务单例注入客户端，并注册对应的 SpEL 锁切面。它不引入任何自有配置前缀，连接与 Redisson 参数由 starter 负责。

适用于定时任务防重、资源互斥、长耗时任务需要看门狗续期等场景；如果只需要 Redis 原生命令实现的轻量锁，可与 `toolkit-cache-redis` 配合使用。

## 核心功能

- 提供 `RedissonBlockLockService`，固定租约使用 `RLock.lock(leaseTime)`，自动续期使用 `RLock.lock()`，不提供等待时间参数。
- 提供 `RedissonReentrantLockService`，固定租约使用 `tryLock(waitTime, leaseTime)`，自动续期使用 `tryLock(waitTime)`；默认等待时间为 3 秒。
- 两种服务都通过内部 `FixedLease`、`AutoRenewal` 对象暴露 `doInLock` 的 `Runnable` 与 `ThrowingCallable` 重载，按 `Duration` 传入等待/租期。
- 提供 `@RedissonBlockLockable`、`@RedissonReentrantLockable` 注解，使用 SpEL 计算锁键，支持 `prefix`、`expireTime`、`timeUnit`，可重入注解额外支持 `waitTime`。
- 提供 `RedissonBlockLockableAspect`、`RedissonReentrantLockableAspect`，在目标方法执行前后完成加锁与释放。
- 提供固定租约/自动续期 × 阻塞锁/可重入锁四种任务运行器接口，统一拼接锁键并委托给对应服务。
- 释放锁前检查 `isHeldByCurrentThread()` 与 `isLocked()`；释放异常只记录日志，避免覆盖业务异常。
- 自动配置注册两个 `RedissonClient` 注入 Bean、两个锁服务 Bean 与两个切面 Bean。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.redisson.lock.RedissonBlockLockService` | 阻塞式锁服务，`instance` 为静态单例 |
| `tutorials4j.toolkit.redisson.lock.RedissonReentrantLockService` | 可重入锁服务，支持 `tryLock` 等待超时，默认等待 3 秒 |
| `tutorials4j.toolkit.redisson.lock.RedissonBlockLockable` | 阻塞锁注解 |
| `tutorials4j.toolkit.redisson.lock.RedissonReentrantLockable` | 可重入锁注解 |
| `tutorials4j.toolkit.redisson.lock.RedissonBlockLockableAspect` | 阻塞锁切面 |
| `tutorials4j.toolkit.redisson.lock.RedissonReentrantLockableAspect` | 可重入锁切面 |
| `tutorials4j.toolkit.redisson.schedule.FixedLeaseBlockLockTaskRunner` | 固定租约阻塞锁任务接口 |
| `tutorials4j.toolkit.redisson.schedule.AutoRenewalBlockLockTaskRunner` | 自动续期阻塞锁任务接口 |
| `tutorials4j.toolkit.redisson.schedule.FixedLeaseReentrantLockTaskRunner` | 固定租约可重入锁任务接口 |
| `tutorials4j.toolkit.redisson.schedule.AutoRenewalReentrantLockTaskRunner` | 自动续期可重入锁任务接口 |
| `tutorials4j.toolkit.redisson.autoconfigure.RedissonToolkitAutoConfiguration` | 自动配置类 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `RedissonToolkitAutoConfiguration` | 无 `@ConditionalOnProperty` 等类级条件；仅依赖容器中存在 `RedissonClient` Bean | 向 `RedissonBlockLockService.instance`、`RedissonReentrantLockService.instance` 注入 `RedissonClient`；注册两个锁服务 Bean、两个注解切面 Bean |

切面装配还要求容器中存在 `SpelMethodBasedExpressionEvaluator`（由 `toolkit-core` 自动配置提供）。

### 自动配置注册

通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册：

```text
tutorials4j.toolkit.redisson.autoconfigure.RedissonToolkitAutoConfiguration
```

### 覆盖与关闭

- 本模块没有 `@ConditionalOnMissingBean`、`@ConditionalOnProperty` 或 `enabled` 开关。
- `RedissonClient` 缺失时，锁服务 Bean 的依赖注入会失败；需先由 `redisson-spring-boot-starter` 提供客户端。
- 可通过排除自动配置类后自行注册 `RedissonClient`/锁切面，或直接使用静态的 `RedissonBlockLockService.instance`、`RedissonReentrantLockService.instance`。
- 没有可覆盖的配置属性；锁超时、前缀等均由注解或方法参数传入。

## 配置项

本模块没有自有的 `@ConfigurationProperties`、`@Value` 或配置前缀，也不读取锁相关配置。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| 无 | - | - | 本模块只消费容器中的 `RedissonClient` Bean |

`RedissonClient` 的连接与客户端参数由 `redisson-spring-boot-starter` 负责。仓库其他服务统一使用的 Redis 连接属性为 Spring Boot 的 `spring.data.redis.*`（见 `docs/nacos/redis.yaml`），本模块不解析、不校验这些属性。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-redisson</artifactId>
    <version>${revision}</version>
</dependency>
```

该依赖会传递引入 `toolkit-aop`、`redisson-spring-boot-starter` 与 `toolkit-core`。

### 最简配置

本模块无自有 YAML 配置。以下为 `redisson-spring-boot-starter` 所需的 Redis 连接示例（属第三方 starter 的标准配置，不是本模块定义）：

```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
```

只要 starter 据此创建出 `RedissonClient` Bean，本模块的自动配置即可完成注入。

## 依赖关系

- 本工程模块：`toolkit-aop`（AspectJ/Spring AOP 运行环境）、`toolkit-core`（`SpelMethodBasedExpressionEvaluator`、错误码、`TaskRunner`/`Lockable` 契约）。
- 关键第三方库：`org.redisson:redisson-spring-boot-starter`（版本由根 POM 的 `redisson.version` 管理）、Spring AOP、Redisson 客户端与 `RLock`。
- 本模块不依赖 `toolkit-cache`，也不注册 Spring `CacheManager`；缓存与锁能力由不同模块独立提供。

## 注意事项与扩展

- 两个锁服务的 `instance` 都是静态单例，自动配置创建出的 Bean 也是同一对象；多个 Spring 上下文会共享静态锁服务状态。
- `FixedLease`、`AutoRenewal` 对象在首次访问后缓存，并持有创建时的 `RedissonClient` 引用；在首次使用后再替换客户端不会更新已缓存的锁对象。
- 阻塞锁的固定租约模式使用 `lock(leaseTime)`，获取锁时会一直阻塞；自动续期模式使用 `lock()` 并交由 Redisson 看门狗续期。两者都没有等待超时参数。
- 可重入锁的固定租约模式使用 `tryLock(waitTime, leaseTime)`，等待超时返回失败并抛 `ACQUIRE_LOCK_FAIL`；`expireTime <= 0` 时走自动续期分支。服务层默认等待时间为 3 秒，注解默认 `waitTime=3000` 毫秒。
- 释放锁只在当前线程持有且锁仍处于锁定状态时调用 `unlock()`；释放失败会记录错误日志但不抛出，以免吞掉业务异常。获取过程被中断时会恢复线程中断标记，并抛出包装后的系统异常。
- 注解锁键统一为 `lockable:` + `prefix` + SpEL 结果；本模块没有额外的键前缀配置。需要在键中体现租户时，应显式放入 `prefix` 或 SpEL 表达式。
- 注解切面依赖 Spring AOP 代理，仅对外部调用生效；同一个类内部的自调用不会经过切面。
- 四种任务运行器的 `run` 方法会捕获执行异常并交给 `Lockable.handleException`：获取锁失败的 `ACQUIRE_LOCK_FAIL` 被静默忽略，其它异常记录日志后不再抛出，任务返回值为 `void`。
- 本模块不包含多租户连接提供者、租户解析器或租户配置；也不负责缓存或 Redisson 客户端连接配置。

## 相关文档

- [035-缓存模块-Redisson 分布式锁实战：可重入锁与阻塞锁的设计与实现](../../docs/blog/035.md)
- [060-调度模块-Redisson vs Redis 原生锁：两种分布式锁实现深度对比](../../docs/blog/060.md)
- [074-示例-基于Redisson的分布式锁在定时任务中的实践与异常模拟](../../docs/blog/074.md)
