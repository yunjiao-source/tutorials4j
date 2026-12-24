# Redis 缓存与分布式锁模块

> `toolkit-cache-redis`：提供 Redis 命名缓存、统一 JSON/键前缀的 Redis 模板、Lua 原子脚本执行器，以及基于 Redis 的注解式分布式锁。

## 模块简介

`toolkit-cache-redis` 是 toolkit 缓存体系的分布式缓存实现模块，同时承担基于 Redis 的分布式锁能力。它通过 `RedisNamedCacheManager` 为每个缓存名称应用独立 TTL、空值策略和键前缀，通过 `RedisTemplateDecorator` 统一暴露 `StringRedisTemplate` 与 JSON `RedisTemplate`，并通过 Lua 脚本执行加锁、解锁、续期等原子操作。

模块依赖 `toolkit-cache`、`toolkit-json`、`toolkit-aop` 和 `spring-boot-starter-data-redis-reactive`。缓存值使用 `toolkit-json` 的 `ObjectMapperCreator` 创建 `GenericJacksonJsonRedisSerializer`；锁切面使用 `toolkit-core` 的 SpEL 方法表达式求值器。

适用于分布式缓存、需要为不同缓存设置不同过期时间的场景，以及需要轻量级 Redis 分布式锁的定时任务或业务方法。

## 核心功能

- `RedisCacheManagerCreator` 实现 `CacheManagerCreator<RedisNamedCacheManager>`，使用非锁定 `RedisCacheWriter` 创建缓存管理器，支持按配置启用统计、统一 JSON 值序列化与自定义配置。
- `RedisNamedCacheManager` 按 `caches.<name>` 为每个缓存设置 TTL、`caching-null-values` 与 `key-prefix`；未配置的缓存名称直接抛出 `NAMED_CACHE_NOT_CONFIG`。
- `RedisCacheToolkitProperties` 提供模板键前缀、统计开关、分隔符，以及继承自 `NamedCacheOptions` 的顶层默认 TTL、空值策略、键前缀和命名缓存映射。
- `RedisTemplateDecorator` 持有并静态暴露 `StringRedisTemplate` 与 `RedisTemplate<Object,Object>`；`ToolkitKeySerializer` 为键统一追加 `template-key-prefix`。
- `RedisScriptExecutor` 封装 `setIfAbsent`、`deleteIfSame`、`checkAndSet`、`checkAndResetExpire`、`incrAndExpire` 五个原子操作，脚本实例按 `ScriptType` 缓存。
- `RedisLockService` 提供固定租约与自动续期两种锁执行方式，使用 UUID 作为持有者标识，并通过 Lua 脚本安全删除和续期。
- `@RedisLockable` 注解结合 `RedisLockableAspect`，按 SpEL 计算锁键；`expireTime > 0` 使用固定租约，否则使用自动续期。
- 提供 `RedisNamedCacheConfigurationCustomizer`、`RedisNamedCacheManagerCustomizer` 扩展点，以及两个锁任务运行器接口。
- 自动配置在缓存类型为 `redis` 时注册 `RedisNamedCacheManager` Bean。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.cache.redis.autoconfigure.RedisCacheToolkitProperties` | 绑定 `tutorials4j.toolkit.cache.redis` |
| `...autoconfigure.NamedCacheOptions` | 单个命名缓存的 TTL、空值策略、键前缀 |
| `...component.RedisCacheManagerCreator` | 创建并复用 `RedisNamedCacheManager` |
| `...component.RedisNamedCacheManager` | 按名称创建 Redis 缓存并应用独立配置 |
| `...component.RedisTemplateDecorator` | 持有 `StringRedisTemplate` 与 JSON `RedisTemplate` 的静态单例 |
| `...support.ToolkitKeySerializer` | 序列化键时统一拼接 `template-key-prefix` |
| `...script.RedisScriptExecutor` | 执行并缓存 Lua 脚本 |
| `...script.ScriptType` | Lua 脚本路径与 `RedisScript<Long>` 的类型枚举 |
| `...lock.RedisLockService` | 固定租约与自动续期锁服务 |
| `...lock.RedisLockable` | 方法级分布式锁注解 |
| `...lock.RedisLockableAspect` | 解析 SpEL 锁键并执行加锁逻辑的切面 |
| `...schedule.FixedLeaseLockTaskRunner` / `AutoRenewalLockTaskRunner` | 带锁任务运行器接口，分别使用固定租约/自动续期 |
| `...support.RedisNamedCacheConfigurationCustomizer` / `RedisNamedCacheManagerCustomizer` | 缓存配置与缓存管理器的定制器扩展点 |
| `...autoconfigure.RedisCacheToolkitAutoConfiguration` | 自动配置类 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `RedisCacheToolkitAutoConfiguration` | 类本身无 `@ConditionalOnProperty` 等类级条件，随依赖加载；仅 `redisNamedCacheManager` Bean 受 `@ConditionalOnRedisCacheType` 控制 | 启用 `RedisCacheToolkitProperties`；注册 `RedisCacheManagerCreator`、`GenericJacksonJsonRedisSerializer`、`RedisTemplateDecorator`、`RedisScriptExecutor`、`RedisLockService`、`RedisLockableAspect`；缓存类型为 `redis` 时注册 `RedisNamedCacheManager` |

装配这些 Bean 时要求容器中已有 `RedisConnectionFactory`、`ObjectMapperCreator`、`SpelMethodBasedExpressionEvaluator`（后两者分别来自 `toolkit-json`、`toolkit-core` 的自动配置）。

### 自动配置注册

通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册：

```text
tutorials4j.toolkit.cache.redis.autoconfigure.RedisCacheToolkitAutoConfiguration
```

### 覆盖与关闭

- 本模块没有 `@ConditionalOnMissingBean`、`@ConditionalOnProperty` 或 `enabled` 开关；只有 `redisNamedCacheManager` 使用 `@ConditionalOnRedisCacheType`。
- 可通过声明 `RedisNamedCacheConfigurationCustomizer`、`RedisNamedCacheManagerCustomizer` Bean 扩展配置；两者均按 Spring `Ordered` 顺序收集。
- 如需替换缓存管理器或关闭整套自动配置，可排除自动配置类后自行声明对应 Bean。
- `RedisLockService`、`RedisTemplateDecorator` 是静态单例，自动配置只是向单例注入依赖并返回同一对象。

## 配置项

绑定前缀为 `tutorials4j.toolkit.cache.redis`。`RedisCacheToolkitProperties` 继承 `NamedCacheOptions`，因此顶层也绑定 `time-to-live`、`caching-null-values`、`key-prefix`。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.cache.redis.template-key-prefix` | `String` | `template:` | 两个 Redis 模板键序列化器的统一前缀 |
| `tutorials4j.toolkit.cache.redis.enable-statistics` | `boolean` | `false` | 是否为 `RedisCacheWriter` 启用统计收集器 |
| `tutorials4j.toolkit.cache.redis.separator` | `String` | `-` | 源码中已绑定，但当前未被任何类读取 |
| `tutorials4j.toolkit.cache.redis.time-to-live` | `Duration` | `30s` | 顶层默认缓存 TTL，写入默认 `RedisCacheConfiguration`；每个命名缓存的 TTL 会再次覆盖 |
| `tutorials4j.toolkit.cache.redis.caching-null-values` | `boolean` | `true` | 顶层默认空值策略；设为 `false` 时默认配置禁用空值缓存 |
| `tutorials4j.toolkit.cache.redis.key-prefix` | `String` | 无 | 顶层继承键，当前源码未读取；命名缓存请使用 `caches.<name>.key-prefix` |
| `tutorials4j.toolkit.cache.redis.caches` | `Map<String, NamedCacheOptions>` | 空 Map | 各命名缓存的独立配置 |
| `tutorials4j.toolkit.cache.redis.caches.<name>.time-to-live` | `Duration` | `30s` | 该命名缓存的 TTL |
| `tutorials4j.toolkit.cache.redis.caches.<name>.caching-null-values` | `boolean` | `true` | 该命名缓存是否允许缓存空值 |
| `tutorials4j.toolkit.cache.redis.caches.<name>.key-prefix` | `String` | 无 | 该命名缓存的键前缀；非空白时调用 `prefixCacheNameWith` |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-cache-redis</artifactId>
    <version>${revision}</version>
</dependency>
```

该依赖会传递引入 `toolkit-cache`、`toolkit-json`、`toolkit-aop` 与 `spring-boot-starter-data-redis-reactive`。

### 最简配置

```yaml
spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379

tutorials4j:
  toolkit:
    cache:
      type: redis
      redis:
        caches:
          users:
            time-to-live: 30m
            caching-null-values: false
            key-prefix: "cacheable:"
```

`spring.data.redis.*` 是 Spring Boot 的标准 Redis 连接配置；本模块自身读取的是 `tutorials4j.toolkit.cache.redis.*`。所有要使用的缓存名称都必须在 `caches` 下声明。

## 依赖关系

- 本工程模块：`toolkit-cache`（缓存抽象与类型条件）、`toolkit-json`（`ObjectMapperCreator`）、`toolkit-aop`（切面运行环境）、`toolkit-core`（传递依赖，提供 SpEL 求值器、线程池与错误码）。
- 关键第三方库：Spring Data Redis、Spring Cache、Lettuce（由 Redis starter 传递）、Jackson/JSON 序列化栈、AspectJ。
- Redis 连接由 `spring-boot-starter-data-redis-reactive` 引入的 Spring Boot 自动配置提供。

## 注意事项与扩展

- 本模块会注册锁切面、脚本执行器、模板装饰器等 Bean，它们不受 "缓存类型为 redis" 条件限制；只要引入模块，这些基础设施就会参与装配。
- 命名缓存必须在 `caches` 中显式配置；未配置的缓存名会在 `createRedisCache` 中抛 `NAMED_CACHE_NOT_CONFIG`。顶层 `time-to-live`、`caching-null-values` 是默认配置的基础值，但顶层 `key-prefix` 当前未被使用。
- 若顶层 `caching-null-values=false`，即使某命名缓存配置为 `true`，默认配置已经禁用空值，命名缓存不会重新启用。
- `ToolkitKeySerializer` 只重写 `serialize`，`deserialize` 不会剥离前缀；该序列化器用于键的编解码路径，不应把带前缀的结果当作原始键使用。
- `template-key-prefix` 作用于 `StringRedisTemplate` 与 `RedisTemplate` 的键（含 hash key），因此脚本执行器和锁使用的键在 Redis 中也会带上该前缀；`@RedisLockable` 拼出的逻辑键为 `lockable:<prefix><SpEL 值>`。
- `RedisScriptExecutor` 按 `ScriptType` 缓存 `RedisScript`；`incrAndExpire` 仅在首次自增（结果为 1）时设置过期时间。
- `RedisLockService` 的固定租约模式只尝试一次 `setIfAbsent`，不等待、不重试，失败即抛 `ACQUIRE_LOCK_FAIL`；自动续期模式默认锁 TTL 为 30 秒、每 9 秒续期一次，续期失败会取消任务。
- 原生 Redis 锁不保证可重入；同一线程嵌套获取同一锁键会失败。切面仅对 Spring 代理的外部方法调用生效，类内自调用不会触发。
- 值序列化受 `ObjectMapperCreator` 的类型白名单约束，反序列化非白名单类型会被拒绝。JSON 序列化器只写类型信息，不会在写出阶段拦截非白名单类型。
- 本模块不提供 Caffeine+Redis 两级缓存管理器，也不包含多租户键隔离配置；租户前缀需自行放入 `template-key-prefix`、`caches.<name>.key-prefix` 或锁的 SpEL 键中。

## 相关文档

- [005-缓存模块-Redis自定义缓存：基于Spring Boot的精细化缓存管理实践](../../docs/blog/005.md)
- [028-缓存模块-命名缓存：多级个性化缓存配置的设计与实现](../../docs/blog/028.md)
- [036-缓存模块-基于 Redis 自定义缓存锁的设计与实现](../../docs/blog/036.md)
- [060-调度模块-Redisson vs Redis 原生锁：两种分布式锁实现深度对比](../../docs/blog/060.md)
- [082-缓存模块-基于 Redis Lua 脚本实现分布式锁与原子操作实战](../../docs/blog/082.md)
