# 基础功能 Web 模块

> `feature-basic-web`：为基础功能提供 REST 接口，覆盖公司、系统配置、字典类型与字典数据的增删改查、分页、树形和按编码查询。

## 模块简介

`feature-basic-web` 位于 `feature-basic-service` 之上，只包含四个 REST Controller 与一个自动配置类，负责把服务层的实体/查询能力暴露为 HTTP 接口。它不定义 DTO、实体或 Repository，也不负责 JPA 扫描；Controller 通过构造器注入服务模块的 Service，并统一使用 Jakarta Validation 校验请求体、Spring Data `Pageable` 分页、`PagedModel` 包装分页结果及 springdoc 注解生成 OpenAPI 文档。

自动配置通过 `@ComponentScan("tutorials4j.feature.basic.controller")` 注册控制器。接口对实体不存在等业务错误通常返回 422，对请求体校验失败返回 400；这两种状态映射依赖宿主引入全局异常处理，本模块本身不包含异常处理器。

## 核心功能

- `CompanyBasicController`（`/basic/companies`）：`POST` 创建（201）、`PUT/DELETE/GET /{company-id}`、`GET /page`、`GET /by-organize-code/{organize-code}`；删除成功 204，不存在时静默成功，按组织编码查询不到时返回 `null`，该查询走 `basic-company` 缓存。
- `ConfigBasicController`（`/basic/configs`）：`POST /create` 创建（201）、`PUT/DELETE/GET /{config-id}`、`GET /by-code/{config-code}`（不存在返回 `null`）、`GET /by-category/{config-category}`、`GET /page`。更新 DTO 不含 `code`，配置编码不可通过更新接口修改。
- `ConfigBasicController` 的分类查询以 `category` 与 `enabled=yes` 构造查询，实际按 `LIKE %category%` 模糊匹配，结果最多 4000 条、未显式排序，并缓存到 `basic-config`。
- `DictDataBasicController`（`/basic/dict-data`）：`POST` 创建（201）、`PUT/DELETE/GET /{dict-data-id}`、`GET /page`；创建时非空 `parentId` 会绑定父字典数据，更新不会重新绑定；创建/更新要求 `name`、`code`、`dictTypeId` 非空。
- `DictTypeBasicController`（`/basic/dict-type`）：字典类型的增删改查与 `/page`、`/root`、`/{dict-type-id}/children`、`/tree`；按主键或编码查询字典数据的 `/by-id/{dict-type-id}/dict-data`、`/by-code/{dict-type-code}/dict-data` 及各自的 `/tree`；另有 `/all-with-map` 与固定返回 `0` 的 `/version`。
- 字典类型 `/root` 会覆盖查询对象的 `allRoot=yes`；`/{dict-type-id}/children` 会覆盖 `parentId` 并将 `allRoot` 设为 `no`；`/tree` 与列表查询不强制设置根节点条件。
- 字典数据分页查询使用 `DictDataVO.withDictType` 转换，会一并填充 `dictType`；单条查询、按字典类型查询字典数据的接口使用 `DictDataVO.of`，不填充 `dictType`。
- 分页接口由 `Pageable` 提供 `page`（从 0 开始）、`size`、`sort`，返回 `PagedModel`；列表接口默认最多返回 4000 条且未显式排序，由 `BaseQuery` 控制。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `controller.CompanyBasicController` | 公司创建、更新、删除、按主键/组织编码查询与分页 |
| `controller.ConfigBasicController` | 系统配置创建、更新、删除、按主键/编码/分类查询与分页 |
| `controller.DictTypeBasicController` | 字典类型 CRUD、根/子/树查询、字典数据查询与映射构建 |
| `controller.DictDataBasicController` | 字典数据创建、更新、删除、按主键查询与分页 |
| `autoconfigure.WebBasicFeatureAutoConfiguration` | 扫描 `tutorials4j.feature.basic.controller` |
| `service.CompanyService` / `ConfigService` / `DictTypeService` / `DictDataService` | 控制器构造器注入的服务依赖，来自 `feature-basic-service` |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `WebBasicFeatureAutoConfiguration` | 模块在 classpath 且 `AutoConfiguration.imports` 被 Spring Boot 加载；类上没有 `@ConditionalOn*` | `@ComponentScan("tutorials4j.feature.basic.controller")`，注册四个 REST Controller；初始化后输出 trace 日志 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册：

```text
tutorials4j.feature.basic.autoconfigure.WebBasicFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有配置开关或条件注解，可通过 `spring.autoconfigure.exclude` 排除 `WebBasicFeatureAutoConfiguration`，或移除依赖。启用后请求仍依赖 `feature-basic-service` 的自动配置与宿主 JPA 扫描/缓存配置；本模块不提供 Controller 级 Bean 替换机制，扩展接口时可新增 `@RestController` 或覆盖同名 Bean。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。接口行为依赖下游缓存与标准 Web/OpenAPI 配置：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.cache.redis.caches.basic-company` | `NamedCacheOptions` | 本模块未定义；仓库示例 TTL 30m | 公司按组织编码查询缓存 |
| `tutorials4j.toolkit.cache.redis.caches.basic-config` | `NamedCacheOptions` | 本模块未定义；仓库示例 TTL 30m | 配置按分类查询缓存 |
| `tutorials4j.toolkit.cache.redis.caches.basic-dict-data` | `NamedCacheOptions` | 本模块未定义；仓库示例 TTL 30m | 字典数据按字典类型查询缓存 |
| `springdoc.*` | 多种 | 由 springdoc 定义 | 控制 OpenAPI 文档与 Swagger UI；本模块只提供注解，示例配置见 `docs/nacos/base.yaml` |
| 无自有配置项 | - | - | 本模块没有 `@ConfigurationProperties`、`@Value` 或开关 |

缓存名称来自 `BasicFeatureConsts`，缓存实现与 TTL 由宿主 `toolkit-cache` 配置决定；未配置时使用宿主 `CacheManager` 默认策略。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-basic-web</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块没有必填 yaml。宿主需为 `feature-basic-service` 配置实体与 Repository 扫描，并提供 Spring Cache 实现；本工程 `service-system` 已按如下方式配置：

```java
@EntityScan(basePackages = "tutorials4j.feature.basic.entity")
@EnableJpaRepositories(
    basePackages = "tutorials4j.feature.basic.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
class BasicJpaConfiguration {
}
```

接口访问控制、JPA 数据源、异常处理与缓存均沿用宿主配置；若不引入 Redis 等缓存实现，需确保存在可用的 Spring Cache `CacheManager`。

## 依赖关系

```text
feature-basic-entity ── feature-basic-service ── feature-basic-web ── service-system
```

`feature-basic-web` 依赖 `feature-basic-service`，并传递依赖 `feature-basic-entity`；服务端可执行工程为 `service-system`。`feature-basic-api` 是并行的消费者接口模块，只依赖实体，不依赖 Web 模块。

## 注意事项与扩展

- 配置创建的路径是 `POST /basic/configs/create`，不是集合根路径；其余模块的创建多为 `POST` 根路径，调用时需注意。
- 配置更新 DTO 不包含 `code`，请求中的编码不会被修改；配置按分类查询实际是模糊匹配，且缓存无失效逻辑，修改配置后可能读取旧值。
- `ConfigSpecification.keyLike` 引用实体中不存在的 `key` 属性，分页查询传入 `key` 条件时应以实际运行结果为准。
- `DictDataVO.disabled` 当前取 `enabled=yes` 为 `true`，与字段名语义相反；消费方应以源码为准。
- 字典类型与字典数据的更新采用整体复制，不会按 DTO 的 `parentId` 重新绑定父节点；更新时未提供的可选字段会被置空。
- 按编码/主键查询时：配置按编码、公司按组织编码不存在返回 `null`；字典类型按编码不存在抛出 `FIND_ENTITY_NOT_EXISTS`（422）。调用方需区分。
- 列表与树形查询默认最多 4000 条且不显式排序；`/all-with-map` 使用 `HashMap` 返回类型编码到字典数据的映射，顺序不确定，也不受该上限约束。
- `/basic/dict-type/version` 当前固定返回 `0`，不读取数据，不能据此判断字典数据是否变更。
- 控制器源码未声明权限/认证注解；认证、鉴权由宿主与网关安全配置决定，422/400 响应转换由宿主全局异常处理决定。
- 控制器与 DTO 的 Swagger 注解较完整，可作为接口契约来源；修改 DTO 校验规则时需同步接口文档与调用方。

## 相关文档

- [030-Web模块-Spring Boot 验证与 OpenAPI 集成实战：从校验规则到文档生成](../../docs/blog/030.md)
- [068-公共模块-Spring Boot 全局异常处理与参数校验实战（上）：架构设计与响应封装](../../docs/blog/068.md)
