# Caffeine 缓存实现模块

> `toolkit-cache-caffeine`：基于 Spring `CaffeineCacheManager` 的命名缓存管理器实现，允许每个缓存名称独立配置过期、容量与统计。

## 模块简介

`toolkit-cache-caffeine` 是 toolkit 缓存体系的本地缓存实现模块。Spring 默认的 `CaffeineCacheManager` 对同一管理器下的缓存使用统一配置，难以满足不同业务的差异化过期时间和容量需求；本模块继承 `CaffeineCacheManager`，在每个缓存创建时按缓存名称读取独立配置。

模块位于 `toolkit-cache` 抽象层与 Caffeine 第三方库之间：向上实现 `CacheManagerCreator`，由 `CacheToolkitAutoConfiguration` 收集；向下使用 `com.github.ben-manes.caffeine` 构建原生缓存。它不依赖 Redis，适合单机本地缓存、读多写少且允许各实例数据不完全一致的热点数据缓存。

## 核心功能

- 实现 `CacheManagerCreator<CaffeineNamedCacheManager>`，返回缓存类型 `CacheType.caffeine`，并通过双重检查锁定保证管理器单例。
- `CaffeineNamedCacheManager` 继承 Spring `CaffeineCacheManager`，重写 `createNativeCaffeineCache`，按缓存名称创建独立 Caffeine 实例。
- 每个命名缓存支持 `maximum-size`、`expire-after-write`，可选 `initial-capacity`、`expire-after-access`、`record-stats`。
- 支持全局 `cache-null-values` 开关，通过 `setAllowNullValues` 控制是否缓存空值。
- 命名缓存未在 `caches` 中声明时直接抛出 `CacheErrorCode.NAMED_CACHE_NOT_CONFIG`，不回退到顶层默认配置。
- 提供带缓存名称参数的构造器，可在构造时预创建并校验指定缓存。
- 自动配置注册创建器，并仅在 `tutorials4j.toolkit.cache.type=caffeine` 时注册 `CaffeineNamedCacheManager` Bean。
- 通过 `AutoConfiguration.imports` 自动装配，无需手工注册 Bean。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.cache.caffeine.autoconfigure.CaffeineCacheToolkitProperties` | 绑定 `tutorials4j.toolkit.cache.caffeine`，包含空值开关与命名缓存映射 |
| `tutorials4j.toolkit.cache.caffeine.autoconfigure.NamedCacheOptions` | 单个命名缓存的 Caffeine 参数 |
| `tutorials4j.toolkit.cache.caffeine.component.CaffeineCacheManagerCreator` | 缓存管理器创建器，单例懒创建并返回 `CacheType.caffeine` |
| `tutorials4j.toolkit.cache.caffeine.component.CaffeineNamedCacheManager` | 基于 Caffeine 的命名缓存管理器 |
| `tutorials4j.toolkit.cache.caffeine.autoconfigure.CaffeineCacheToolkitAutoConfiguration` | 自动配置类，注册创建器与命名缓存管理器 Bean |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `CaffeineCacheToolkitAutoConfiguration` | 类本身无 `@ConditionalOnProperty` 等类级条件，随依赖加载 | 启用 `CaffeineCacheToolkitProperties`；注册 `CaffeineCacheManagerCreator` Bean；当 `tutorials4j.toolkit.cache.type=caffeine` 时注册 `CaffeineNamedCacheManager` Bean（`@ConditionalOnCaffeineCacheType`） |

### 自动配置注册

通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册：

```text
tutorials4j.toolkit.cache.caffeine.autoconfigure.CaffeineCacheToolkitAutoConfiguration
```

### 覆盖与关闭

- 本模块没有 `@ConditionalOnMissingBean`、`@ConditionalOnProperty` 或 `enabled` 开关；两个 Bean 的注册逻辑均由上述自动配置类控制。
- 命名缓存管理器 Bean 受 `@ConditionalOnCaffeineCacheType` 控制；即使缓存类型为 `redis`，`CaffeineCacheManagerCreator` 仍会注册，只是不会暴露 `CaffeineNamedCacheManager` Bean。
- 可通过排除自动配置类、或在排除后自行声明 `CacheManagerCreator`/`CacheManager` Bean 的方式替换默认实现。
- `cacheNullValues` 与各命名缓存参数只能通过本模块配置属性调整，没有单独的 Bean 开关。

## 配置项

绑定前缀为 `tutorials4j.toolkit.cache.caffeine`。`CaffeineCacheToolkitProperties` 继承 `NamedCacheOptions`，因此顶层也暴露 `expire-after-write` 等继承键，但当前源码在创建命名缓存时只读取 `caches.<name>` 下的配置（`cache-null-values` 除外）。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.cache.caffeine.cache-null-values` | `boolean` | `true` | 是否允许缓存空值，传入 `CaffeineNamedCacheManager` |
| `tutorials4j.toolkit.cache.caffeine.caches` | `Map<String, NamedCacheOptions>` | 空 Map | 各命名缓存的独立配置，键为缓存名称 |
| `tutorials4j.toolkit.cache.caffeine.caches.<name>.expire-after-write` | `Duration` | `30s` | 写入后过期时间 |
| `tutorials4j.toolkit.cache.caffeine.caches.<name>.expire-after-access` | `Duration` | 无 | 访问后过期时间，未配置时不启用 |
| `tutorials4j.toolkit.cache.caffeine.caches.<name>.record-stats` | `boolean` | `false` | 是否开启 Caffeine 统计 |
| `tutorials4j.toolkit.cache.caffeine.caches.<name>.initial-capacity` | `Integer` | 无 | 初始容量，未配置时使用 Caffeine 默认值 |
| `tutorials4j.toolkit.cache.caffeine.caches.<name>.maximum-size` | `int` | `2000` | 最大缓存条目数 |
| `tutorials4j.toolkit.cache.caffeine.expire-after-write` | `Duration` | `30s` | 顶层继承键，当前未参与命名缓存创建 |
| `tutorials4j.toolkit.cache.caffeine.expire-after-access` | `Duration` | 无 | 顶层继承键，当前未参与命名缓存创建 |
| `tutorials4j.toolkit.cache.caffeine.record-stats` | `boolean` | `false` | 顶层继承键，当前未参与命名缓存创建 |
| `tutorials4j.toolkit.cache.caffeine.initial-capacity` | `Integer` | 无 | 顶层继承键，当前未参与命名缓存创建 |
| `tutorials4j.toolkit.cache.caffeine.maximum-size` | `int` | `2000` | 顶层继承键，当前未参与命名缓存创建 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-cache-caffeine</artifactId>
    <version>${revision}</version>
</dependency>
```

该依赖会传递引入 `toolkit-cache` 与 `com.github.ben-manes.caffeine:caffeine`。

### 最简配置

```yaml
tutorials4j:
  toolkit:
    cache:
      type: caffeine
      caffeine:
        cache-null-values: true
        caches:
          users:
            expire-after-write: 30m
            expire-after-access: 10m
            maximum-size: 2000
            initial-capacity: 100
            record-stats: false
```

`type` 必须显式设为 `caffeine`（默认值为 `redis`），否则 Spring 容器中不会注册 `CaffeineNamedCacheManager`。

## 依赖关系

- 本工程模块：`toolkit-cache`（缓存类型、创建器接口、条件注解与错误码）、`toolkit-core`（传递依赖）。
- 关键第三方库：`com.github.ben-manes.caffeine:caffeine`、Spring Cache/Spring Context。
- 运行期还需 Spring Boot Cache 自动配置环境；`spring-boot-starter-cache` 由 `toolkit-cache` 传递引入。

## 注意事项与扩展

- 每个要使用的缓存名称都必须在 `caches` 下显式配置；顶层 `expire-after-write`、`maximum-size` 等继承键不会被当作默认配置回退，未配置的缓存访问会抛 `NAMED_CACHE_NOT_CONFIG`。
- `cache-null-values=false` 时，`CaffeineCacheManager` 不允许写入空值，经 Spring `Cache` 写入 `null` 会抛 `IllegalArgumentException`。
- 当前只应用 `maximumSize`、`expireAfterWrite`、可选的 `initialCapacity`/`expireAfterAccess` 与 `recordStats`；没有 `refreshAfterWrite`、Caffeine `CacheLoader` 或同步加载器配置。
- Caffeine 是进程内缓存，多实例之间不共享数据，也没有与 Redis 的自动失效/回源联动；需要分布式一致性时应改用 Redis 缓存或自行组合两级缓存。
- `CaffeineCacheManagerCreator` 使用双重检查锁定复用管理器实例；同一创建器内多次 `getInstance()` 返回同一对象。
- 带名称参数的构造器会调用 `setCacheNames` 立即创建缓存，遇到未配置的名称会快速失败，适合启动期校验缓存声明。

## 相关文档

- [004-缓存模块-Caffeine缓存自定义：构建灵活的Spring Boot缓存管理器](../../docs/blog/004.md)
- [028-缓存模块-命名缓存：多级个性化缓存配置的设计与实现](../../docs/blog/028.md)
- [064-缓存模块-两级缓存实战：基于 Caffeine 和 Redis 的多级缓存设计与实现](../../docs/blog/064.md)
