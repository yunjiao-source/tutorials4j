# 基础功能服务模块

> `feature-basic-service`：基础功能的 Repository、Service、动态查询与缓存装配层，负责公司、系统配置、字典类型和字典数据的持久化与业务规则。

## 模块简介

`feature-basic-service` 位于 `feature-basic-entity` 之上，提供四个 Spring Data JPA Repository、四个业务 Service、四组 `BaseQuery`/`Specification` 查询条件，以及一个启用了缓存的自动配置类。模块本身不包含 Controller、DTO、实体和 JPA 扫描配置，供 `feature-basic-web` 与直接依赖基础实体的服务复用。

Service 均实现 `toolkit-data-hibernate` 的 `BaseService`，复用 `fetchById`、`findAll(query)`、`findByPage(query, pageable)`、`count(query)` 等能力；写操作主要依赖 `BeanUtils.copyProperties` 整体复制，创建字典类型/字典数据时会按非空 `parentId` 查询并绑定父节点。

## 核心功能

- `CompanyService` 提供创建、更新、删除；更新与删除均先按主键查询，删除在不存在时静默成功。`CompanyRepository.findByOrganizeCode` 使用 `@Cacheable("basic-company")`，按组织编码缓存查询结果。
- `ConfigService` 提供创建、更新、删除及 `findValidByCategory`；后者以 `category` 与 `enabled=yes` 构造 `ConfigQuery`，结果按分类缓存到 `basic-config`。
- `DictDataService` 提供创建、更新、删除与 `findByDictTypeId`；创建时 `parentId` 非空会查询并绑定父字典数据，更新不重新绑定；按字典类型查询的结果缓存到 `basic-dict-data`。
- `DictTypeService` 提供创建、更新、删除与 `findByCode`；创建时按非空 `parentId` 绑定父字典类型，编码不存在时抛出 `FIND_ENTITY_NOT_EXISTS`。
- `CompanyRepository`、`ConfigRepository`、`DictTypeRepository` 提供按编码查询；`DictDataRepository` 提供按查询条件分页、按字典类型列表查询、按启用状态集合查询与计数，分页查询通过 `@EntityGraph(attributePaths = {"dictType"})` 预加载所属类型。
- `DictTypeRepository.findAllAndFetch` 使用 `EntityGraph` 一次加载全部类型及其 `dictDataList`，不受列表查询默认上限约束；`DictDataRepository.findAll(spec, pageable)` 被重写以预加载 `dictType`。
- `CompanyQuery`、`ConfigQuery`、`DictDataQuery`、`DictTypeQuery` 通过 `addSpec` 把非空条件以 `AND` 组合；`DictDataQuery`/`DictTypeQuery` 的 `allRoot=yes` 追加根节点条件，`no` 时不追加。
- `CompanySpecification`、`ConfigSpecification`、`DictDataSpecification`、`DictTypeSpecification` 提供对应查询条件的工厂方法；字符串模糊条件为空白时返回 `null` 不参与查询。
- `ServiceBasicFeatureAutoConfiguration` 启用 Spring Cache 并扫描 `tutorials4j.feature.basic.service`；模块只声明缓存注解，缓存实现与命名策略由宿主提供。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `repository.CompanyRepository` | 公司仓储，按组织编码查询并缓存 |
| `repository.ConfigRepository` | 配置仓储，按编码、分类查询 |
| `repository.DictDataRepository` | 字典数据仓储，分页预加载字典类型、按类型查询与计数 |
| `repository.DictTypeRepository` | 字典类型仓储，按编码查询与预加载字典数据 |
| `service.CompanyService` / `ConfigService` | 公司、配置的创建更新删除与分类查询 |
| `service.DictDataService` / `DictTypeService` | 字典数据、字典类型的创建更新删除与查询 |
| `service.*Query` | `CompanyQuery`、`ConfigQuery`、`DictDataQuery`、`DictTypeQuery` |
| `service.*Specification` | 与 Query 配套的 JPA Specification 工厂 |
| `autoconfigure.ServiceBasicFeatureAutoConfiguration` | 启用缓存并扫描服务组件 |
| `META-INF/tutorials4j/json-type-white-list.conf` | JSON 反序列化白名单，列出实体与字典 VO 类型 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ServiceBasicFeatureAutoConfiguration` | 模块在 classpath 且 `AutoConfiguration.imports` 被 Spring Boot 加载；类上没有 `@ConditionalOn*` | `@EnableCaching`、`@ComponentScan("tutorials4j.feature.basic.service")`，初始化后输出 trace 日志 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册：

```text
tutorials4j.feature.basic.autoconfigure.ServiceBasicFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有配置开关或条件注解。可通过 `spring.autoconfigure.exclude` 排除该自动配置，或移除依赖；排除后需自行注册服务类并启用缓存。宿主可提供自定义 `CacheManager` 覆盖缓存策略；实体扫描与 Repository 扫描不由本模块完成，必须在宿主通过 `@EntityScan`、`@EnableJpaRepositories` 配置（本工程见 `service-system` 的 `SystemServiceConfiguration`）。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。运行时影响本模块的配置来自宿主的 JPA 与缓存配置（缓存属性由 `toolkit-cache` 提供，本模块的 pom 不直接引入缓存实现）：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.cache.type` | `CacheType` | `redis` | `toolkit-cache` 的缓存类型选择，决定 `@EnableCaching` 使用的 `CacheManager` |
| `tutorials4j.toolkit.cache.redis.caches.basic-company` | `NamedCacheOptions` | 本模块未定义；仓库示例 TTL 30m | 公司按组织编码查询的命名缓存 |
| `tutorials4j.toolkit.cache.redis.caches.basic-config` | `NamedCacheOptions` | 本模块未定义；仓库示例 TTL 30m | 配置按分类查询的命名缓存 |
| `tutorials4j.toolkit.cache.redis.caches.basic-dict-data` | `NamedCacheOptions` | 本模块未定义；仓库示例 TTL 30m | 字典数据按字典类型查询的命名缓存 |
| `spring.jpa.*` | 多种 | Spring Boot 默认 | 数据源、方言、DDL 与物理命名策略；实体和 Repository 需由宿主扫描 |

仓库示例的命名缓存配置见 `docs/nacos/cache.yaml`，其中三个缓存均设置 `caching-null-values: false`、`key-prefix: cacheable:`。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-basic-service</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块没有必填 yaml。宿主需注册 JPA 实体与 Repository，并保证有可用的 Spring Cache 实现：

```java
@EntityScan(basePackages = "tutorials4j.feature.basic.entity")
@EnableJpaRepositories(
    basePackages = "tutorials4j.feature.basic.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
class BasicJpaConfiguration {
}
```

缓存可按宿主实际实现覆盖，以下为仓库公共配置中的命名缓存示例：

```yaml
tutorials4j:
  toolkit:
    cache:
      type: redis
      redis:
        caches:
          basic-company:
            time-to-live: 30m
            caching-null-values: false
            key-prefix: 'cacheable:'
```

## 依赖关系

```text
feature-core ─────────────┐
toolkit-data-hibernate ───┴─ feature-basic-entity ─┬─ feature-basic-service ─ feature-basic-web ─ service-system
                                                   └─ feature-basic-api ─ service-test
```

`feature-basic-service` 只声明依赖 `feature-basic-entity`；JPA 基类、查询抽象与主键生成器通过实体模块传递获得。缓存实现、数据源、实体/Repository 扫描均由宿主提供。

## 注意事项与扩展

- 三个 `@Cacheable` 只有读缓存，没有对应的 `@CacheEvict`；更新或删除后可能读到旧值，需在宿主配置较短 TTL 或自行补充失效逻辑。
- `ConfigSpecification.keyLike` 查询 `root.get("key")`，但 `ConfigEntity` 没有 `key` 属性（配置键字段为 `code`）；传入 `key` 查询条件时应以源码和实际运行结果为准，扩展时可将其修正为编码字段。
- `ConfigSpecification.categoryEqual` 实际使用 `LIKE %category%` 模糊匹配，方法名并不代表精确匹配；`ConfigBasicController` 的接口说明也明确提示了这一点。
- `CompanyService`、`ConfigService`、`DictDataService`、`DictTypeService` 的 `create` 未显式标注 `@Transactional`，但 `Repository.save` 自带事务；`update`、`delete` 使用 `@Transactional(rollbackFor = Exception.class)`。
- 更新采用整体属性复制，未提供的可选属性会被置空；字典类型/字典数据的更新不会按 DTO 的 `parentId` 重新绑定父节点。
- 列表查询默认最多返回 `DefaultConsts.MAX_JPA_FIND_COUNT_BY_QUERY`（4000）条，未显式排序；可通过 `BaseQuery.queryLimit(int)` 或 `noQueryLimit()` 调整。`findAllAndFetch` 不走该上限。
- `META-INF/tutorials4j/json-type-white-list.conf` 当前包含 `tutorials4j.feature.basic.model.DictDataList`，但仓库中未找到该类（另有 `CompanyEntity`、`ConfigEntity`、`DictDataVO`）；该条目的实际用途应以源码为准。
- 本模块不提供 Controller 与 Bean Validation 的 Web 处理；`@Valid` 校验结果、错误码到 HTTP 状态的映射由 Web 层和宿主全局异常处理决定。
- 扩展查询条件时，优先在对应 `*Specification` 增加工厂方法并在 `*Query.addSpec` 中调用；新增缓存时须同步在宿主命名缓存配置中声明缓存名。

## 相关文档

- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
- [028-缓存模块-命名缓存：多级个性化缓存配置的设计与实现](../../docs/blog/028.md)
