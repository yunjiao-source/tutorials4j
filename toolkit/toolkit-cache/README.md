# 缓存基础模块

> `toolkit-cache`：在 Spring Cache 之上提供缓存类型抽象、缓存模板与可扩展的 `CacheManager` 工厂，为 Caffeine、Redis 实现模块提供统一接入层。

## 模块简介

`toolkit-cache` 是 toolkit 缓存体系的公共抽象层。它不直接绑定某一种缓存中间件，而是通过 `CacheType`、`CacheManagerCreator` 和 `CacheManagerFactory`，把"具体缓存管理器由哪个实现模块创建"与"业务代码如何获取缓存"解耦。

模块依赖 `toolkit-core` 和 `spring-boot-starter-cache`，自身不引入 Caffeine 或 Redis 客户端。运行时需要同时引入 `toolkit-cache-caffeine` 或 `toolkit-cache-redis` 等实现模块；具体使用哪一种由 `tutorials4j.toolkit.cache.type` 决定，默认值为 `redis`。

适用于需要统一缓存操作入口、按配置切换本地/分布式缓存，或希望在 Spring Cache 之上补充 `createIfAbsent`、异步加载等便捷操作的业务工程。若业务只需要 Spring 原生 `@Cacheable`，也可以直接使用实现模块注册的 `CacheManager`。

## 核心功能

- 定义缓存实现类型枚举 `CacheType`，当前仅包含 `caffeine` 与 `redis`。
- 定义 `CacheManagerCreator<T extends CacheManager>`，继承 `BeanCreator<T>`，由具体实现模块声明自己负责的缓存类型并创建管理器实例。
- 通过静态单例 `CacheManagerFactory` 收集容器中的所有创建器，按 `CacheType` 查找并返回对应管理器；未找到时抛出 `CacheErrorCode.CACHE_MANAGER_NOT_EXIST`。
- 提供 `@ConditionalOnCaffeineCacheType`、`@ConditionalOnRedisCacheType` 及对应 `Condition` 实现，使实现模块可以按 `tutorials4j.toolkit.cache.type` 条件装配。
- 提供 `CacheTemplate<K,V>`，封装 `put`、`putIfAbsent`、`get`、`exists`、`delete`、`create`、`valueGenerator` 以及基于 `CompletableFuture` 的 `retrieve`。
- 提供 `AbstractCacheTemplate<K,V>`，基于 Spring `Cache` 实现通用操作，并在首次访问时通过 `CacheManagerFactory` 懒加载底层缓存。
- 提供 `AbstractCounterCacheTemplate<K>`，固定值类型为 `Integer`，提供 `counting(K)` 累加与 `check(K,long)` 上限判断。
- 提供缓存错误码 `NAMED_CACHE_NOT_CONFIG`、`CACHE_MANAGER_NOT_EXIST`，供实现模块统一抛出。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.cache.CacheType` | 缓存实现类型枚举，当前为 `caffeine`、`redis` |
| `tutorials4j.toolkit.cache.CacheManagerCreator` | 缓存管理器创建器接口，声明 `getCacheType()`，继承 `BeanCreator` |
| `tutorials4j.toolkit.cache.component.CacheManagerFactory` | 创建器注册与按类型查找管理器的静态单例工厂 |
| `tutorials4j.toolkit.cache.template.CacheTemplate` | 缓存模板接口，定义读写、创建、删除与异步访问 |
| `tutorials4j.toolkit.cache.template.AbstractCacheTemplate` | 模板抽象基类，基于 Spring `Cache` 实现默认行为 |
| `tutorials4j.toolkit.cache.template.AbstractCounterCacheTemplate` | 计数器模板基类，值类型固定为 `Integer` |
| `tutorials4j.toolkit.cache.context.ConditionalOnCaffeineCacheType` | 条件注解：仅当缓存类型为 `caffeine` |
| `tutorials4j.toolkit.cache.context.ConditionalOnRedisCacheType` | 条件注解：仅当缓存类型为 `redis` |
| `tutorials4j.toolkit.cache.autoconfigure.CacheToolkitProperties` | 绑定 `tutorials4j.toolkit.cache` 的配置属性 |
| `tutorials4j.toolkit.cache.autoconfigure.CacheToolkitAutoConfiguration` | 注册配置属性与 `CacheManagerFactory` Bean |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `CacheToolkitAutoConfiguration` | 无 `@Conditional*` 条件，也不检查实现模块是否在类路径 | 启用 `CacheToolkitProperties`；创建 `CacheManagerFactory` Bean，并将容器中所有 `CacheManagerCreator<?>`（按 Spring `Ordered` 顺序）写入工厂单例 |

### 自动配置注册

通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册：

```text
tutorials4j.toolkit.cache.autoconfigure.CacheToolkitAutoConfiguration
```

### 覆盖与关闭

- 本模块没有 `@ConditionalOnMissingBean`、`@ConditionalOnProperty` 或 `enabled` 开关；自动配置类一旦随依赖加载就会注册 `CacheManagerFactory`。
- 缓存实现由 `tutorials4j.toolkit.cache.type` 选择，但该属性只参与实现模块的条件装配和 `CacheManagerFactory.getCacheManager()` 的类型匹配，不会关闭本模块。
- 可新增自定义 `CacheManagerCreator` Bean 参与选择；`CacheManagerFactory` 按 `orderedStream()` 顺序遍历，返回第一个 `getCacheType()` 匹配的创建器。
- 如需整体关闭，可通过 `@SpringBootApplication(exclude = CacheToolkitAutoConfiguration.class)` 或 `spring.autoconfigure.exclude` 排除自动配置类。
- 若指定类型没有任何对应创建器，`getCacheManager` 会抛出 `CACHE_MANAGER_NOT_EXIST`。

## 配置项

本模块只有一个自有配置项，绑定前缀为 `tutorials4j.toolkit.cache`。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.cache.type` | `CacheType`（`caffeine`/`redis`） | `redis` | 选择缓存管理器类型；条件注解、工厂查找均读取该值 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-cache</artifactId>
    <version>${revision}</version>
</dependency>
```

本模块只提供抽象，需再引入 `toolkit-cache-caffeine` 或 `toolkit-cache-redis` 才能获得具体 `CacheManager`。

### 最简配置

```yaml
tutorials4j:
  toolkit:
    cache:
      type: redis
```

`type` 默认为 `redis`，此处显式配置便于阅读。使用 Caffeine 时必须把值改为 `caffeine`，并确保已引入 `toolkit-cache-caffeine`。

## 依赖关系

- 本工程模块：`toolkit-core`（`BeanCreator`、错误码、配置常量）、`spring-boot-starter-cache`。
- 关键第三方库：Spring Cache、Spring Context；不直接依赖 Caffeine、Redis 客户端或 Redisson。
- 实现模块：`toolkit-cache-caffeine`、`toolkit-cache-redis`；二者均依赖本模块并向容器贡献 `CacheManagerCreator`。

## 注意事项与扩展

- 当前源码只定义 `caffeine`、`redis` 两种类型，没有"两级缓存"类型或两级 `CacheManager` 实现；如需要二级缓存需在业务层或新增模块中自行组合。
- `CacheManagerFactory.instance` 是静态单例，创建器列表在容器启动时被整体替换；多个 Spring 上下文或测试上下文并行时共享该静态状态。
- `AbstractCacheTemplate` 的 `getCache()` 使用 `volatile` 字段加同步双重检查，首次访问时通过 `CacheManagerFactory` 获取 Spring `Cache`；因此必须存在匹配的创建器，否则在首次读写时抛错。
- `AbstractCounterCacheTemplate.counting()` 在缓存为空时先通过 `create(key)` 写入初始值 `1`，但本次方法返回的仍是旧局部变量 `0`；第二次调用返回 `2`。`check()` 为 `protected`，`counting()` 本身不自动抛出上限异常。
- `CacheTemplate.retrieve(K)` 返回 `CompletableFuture<?>`，最终类型取决于底层 Spring `Cache` 实现。
- `CacheType` 条件使用 `Binder` 直接读取环境，未配置时按 `redis` 处理；这与 `CacheToolkitProperties` 的默认值一致。

## 相关文档

- [012-缓存模块-基于 Spring Cache 的缓存操作模版，支持Caffeine缓存、Redis缓存及两级缓存](../../docs/blog/012.md)
- [013-缓存模块-基于Redis的计数器缓存模板设计](../../docs/blog/013.md)
- [020-缓存模块-基于 BeanCreator 的缓存管理器创建器模式](../../docs/blog/020.md)
- [028-缓存模块-命名缓存：多级个性化缓存配置的设计与实现](../../docs/blog/028.md)
