# Hibernate 数据工具包

> `toolkit-data-hibernate`：基于 Spring Data JPA/Hibernate 的雪花主键、审计实体、Specification 查询仓储与 JPA 审计自动配置。

## 模块简介

本模块是 toolkit 数据访问体系的 Hibernate 实现，依赖 `toolkit-data` 与 `spring-boot-starter-data-jpa`。它不提供业务实体或 Spring Data 仓储扫描，而是提供可继承的实体父类、可扩展的查询对象、自定义仓储实现、读/写服务接口，以及基于雪花算法的主键生成器和 JPA 审计自动配置。

`BaseEntity` 面向需要主键、乐观锁和审计字段的业务实体；`BaseQuery` + `QueryRepositoryImpl` 面向动态条件查询；`ReadableService`/`WriteableService` 则把常见 Repository 操作收敛为接口默认方法，业务服务只需提供 `getRepository()`。命名策略 `SuffixUnderscoreNamingStrategy` 作为可选的物理列名扩展保留，不会自动启用。

## 核心功能

- 提供 `@SnowflakeIdGenerator` 注解和 `SnowflakeIdentifierGenerator`，为 `Long`、`String` 主键生成雪花 ID。
- `BaseIdEntity` 统一声明雪花主键，并按具体类型与非空主键实现 `equals`/`hashCode`，同时提供空的 `@PrePersist`、`@PreUpdate`、`@PreRemove` 钩子。
- `BaseEntity` 在 `BaseIdEntity` 上增加 `@Version` 乐观锁以及创建人、创建时间、最后修改人、最后修改时间，注册 `AuditingEntityListener` 自动填充审计信息；两个时间字段在构造时默认初始化为 `Instant.now()`，审计人字段默认 `null`。
- `BaseQuery` 以 `Specification` 列表构建动态查询，`findAll(BaseQuery)` 默认最多返回 4000 条，并支持 `queryLimit(int)` 和 `noQueryLimit()`。
- `BaseRepository` 聚合 `JpaRepository`、`JpaSpecificationExecutor` 与 `QueryRepository`；`QueryRepositoryImpl` 提供按 `BaseQuery` 查询、计数、分页的默认实现。
- `ReadableService`、`WriteableService`、`BaseService` 提供查询、分页、保存、删除、刷新的默认委托方法。
- 自动配置类启用 `@EnableJpaAuditing`，并注册基于 `SecurityUtils.getAccountOptional()` 的 `AuditorAware<String>`。
- `SuffixUnderscoreNamingStrategy` 保留蛇形命名转换，并仅对物理列名追加下划线后缀。

## 核心类与目录

以下类均位于 `tutorials4j.toolkit.data.hibernate` 下。

| 类/包 | 说明 |
| --- | --- |
| `autoconfigure.HibernateDataToolkitAutoConfiguration` | 自动配置类：启用 JPA 审计并注册 `AuditorAware<String>` |
| `domain.BaseIdEntity` | `@MappedSuperclass`；声明 `@Id @SnowflakeIdGenerator` 主键、主键相等性与 JPA 生命周期钩子 |
| `domain.BaseEntity` | 在 `BaseIdEntity` 上增加 `@Version` 版本、创建/修改时间和创建/修改人；注册 `AuditingEntityListener` |
| `domain.BaseQuery` | 抽象 `Specification` 查询对象；`addSpec()` 收集条件并按 AND 组合，支持查询数量限制 |
| `domain.QueryRepository` | 声明 `findAll(BaseQuery)`、`count(BaseQuery)`、`findAll(BaseQuery, Pageable)` |
| `domain.QueryRepositoryImpl` | 继承 `SimpleJpaRepository`，基于 JPA Criteria API 实现 `QueryRepository` |
| `domain.BaseRepository` | `@NoRepositoryBean`；聚合 `JpaRepository`、`JpaSpecificationExecutor`、`QueryRepository` |
| `domain.ReadableService` | 只读服务默认方法：主键、`Specification`、`Example`、分页与 `BaseQuery` 查询 |
| `domain.WriteableService` | 在只读能力上增加 `save`、`saveAll`、`saveAndFlush`、`delete`、`flush` 等写操作 |
| `domain.BaseService` | 组合读写能力的服务接口，仅 `getRepository()` 为抽象方法 |
| `domain.StringIdOnly` | 仅暴露 `String getId()` 的主键投影接口 |
| `generator.SnowflakeIdGenerator` | `@IdGeneratorType` 注解，绑定 `SnowflakeIdentifierGenerator`，可标注字段或 getter |
| `generator.SnowflakeIdentifierGenerator` | Hibernate `IdentifierGenerator`；仅支持 `Long`/`String` 主键，委托 `SnowflakeUtils` |
| `support.SuffixUnderscoreNamingStrategy` | 物理命名策略：表名等沿用蛇形策略，列名额外追加 `_` |
| `src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 自动配置注册清单 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.data.hibernate.autoconfigure.HibernateDataToolkitAutoConfiguration` | 无类级 `@Conditional*` 条件，引入模块后由 `AutoConfiguration.imports` 加载 | 启用 `@EnableJpaAuditing`；注册 Bean `simpleAuditorAware`，类型为 `AuditorAware<String>`，返回 `SecurityUtils::getAccountOptional`。JPA 审计同时注册 `jpaAuditingHandler`，并驱动实体上的 `AuditingEntityListener` |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中登记：

```text
tutorials4j.toolkit.data.hibernate.autoconfigure.HibernateDataToolkitAutoConfiguration
```

引入依赖后由 Spring Boot 自动加载，无需 `@Import`。`@EnableJpaAuditing` 需要的 JPA 元模型由应用的数据源与 JPA 自动配置提供。

### 覆盖与关闭

- `simpleAuditorAware` 没有 `@ConditionalOnMissingBean`，自定义 `AuditorAware` Bean 不会让自动配置退让，可能形成多个同类型 Bean。需要替换时，建议为自定义 Bean 加 `@Primary`；或排除本自动配置后自行声明 `@EnableJpaAuditing` 与 `AuditorAware`。
- 可用 `spring.autoconfigure.exclude=tutorials4j.toolkit.data.hibernate.autoconfigure.HibernateDataToolkitAutoConfiguration` 完全关闭本模块的自动配置；关闭后，实体上的 `@CreatedBy` 等注解仍需自行启用 JPA 审计才能填充。
- 本模块没有 `enabled` 属性、`@ConditionalOnProperty` 或分项开关，`AuditorAware` 与审计能力不能通过配置单独关闭。
- `QueryRepositoryImpl` 不会被自动注册为仓储基类。使用 `BaseQuery` 查询时必须通过 `@EnableJpaRepositories(..., repositoryBaseClass = QueryRepositoryImpl.class)` 或 XML 等价的仓储基类配置显式启用。
- `SuffixUnderscoreNamingStrategy` 不在自动配置中注册，需要时通过 `spring.jpa.hibernate.naming.physical-strategy` 指定。

## 配置项

本模块没有 `@ConfigurationProperties`，也没有 `@Value`。与模块行为相关的配置全部来自 Spring Boot/Spring Data JPA 的标准键，本模块不新增前缀：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.jpa.hibernate.naming.physical-strategy` | 类名 | Spring Boot 默认策略 | 设为 `tutorials4j.toolkit.data.hibernate.support.SuffixUnderscoreNamingStrategy` 后启用列名下划线后缀 |
| `spring.jpa.open-in-view` | `boolean` | 由 Spring Boot 定义 | 控制是否在请求期间保持 `EntityManager`；仓库 Nacos 示例设置为 `false` |
| `spring.jpa.hibernate.ddl-auto` | `String` | 由 Spring Boot 定义 | 控制建表/校验模式，仓库 Nacos 示例使用 `update` |
| `spring.jpa.show-sql` | `boolean` | 由 Spring Boot 定义 | 是否输出 SQL，仓库 Nacos 示例使用 `true` |

雪花 ID 参数不属于 Spring 配置：`SnowflakeUtils` 读取 JVM 系统属性 `TUTORIALS4J_WORKER_ID` 与 `TUTORIALS4J_DATACENTER_ID`，未配置或值非法时均使用默认值 `1`，需要在启动参数中通过 `-D` 设置。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-data-hibernate</artifactId>
    <version>${revision}</version>
</dependency>
```

该依赖传递引入 `toolkit-data`、`spring-boot-starter-data-jpa`（Spring Data JPA、Hibernate、Jakarta Persistence）以及 `toolkit-core`（`SnowflakeUtils`、`SecurityUtils`、`DefaultConsts` 等）。

### 最简配置

只需提供标准数据源与 JPA 配置，自动配置随依赖加载：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/demo
    username: root
    password: secret
  jpa:
    hibernate:
      ddl-auto: update
```

定义实体、仓储并接入仓储基类：

```java
@Entity
public class DemoEntity extends BaseEntity<String> {}

public interface DemoRepository extends BaseRepository<DemoEntity, String> {}

@Configuration
@EntityScan(basePackages = "com.example.demo.entity")
@EnableJpaRepositories(
    basePackages = "com.example.demo.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
class DemoJpaConfiguration {}
```

业务服务只需实现 `BaseService` 的 `getRepository()`，即可直接使用 `save`、`fetchById`、`findByPage`、`findAll(BaseQuery)` 等方法。若需要列名下划线后缀，再在 YAML 中增加 `spring.jpa.hibernate.naming.physical-strategy` 的配置。

## 依赖关系

- `toolkit-data`：实体契约 `Entity`、`IdEntity`、`AuditingEntity`、`VersionEntity`，以及 `DataErrorCode` 等公共能力。
- `toolkit-core`（传递）：`SnowflakeUtils`、`SecurityUtils`、`DefaultConsts.MAX_JPA_FIND_COUNT_BY_QUERY`、`SymbolConsts`。
- `spring-boot-starter-data-jpa`：Spring Data JPA、Hibernate 与 Jakarta Persistence。
- `toolkit-json`（由 `toolkit-data` 传递）：JSON 支持；`spring-security-core` 由 `toolkit-core` 传递，仅用于读取安全上下文。

## 注意事项与扩展

- `DataErrorCode` 位于 `toolkit-data`，`ReadableService.fetchById` 在实体不存在时抛出异常；`BaseQuery` 默认上限 4000 来自 `toolkit-core` 的 `DefaultConsts.MAX_JPA_FIND_COUNT_BY_QUERY`，升级这些模块时需同步确认。
- `QueryRepositoryImpl.findAll(BaseQuery)` 在限制大于 0 时实际查询 `limit + 1` 条：超过限制则截断，并仅在限制等于默认值 4000 时输出警告；`noQueryLimit()` 将限制设为 `-1`，此时不设置最大结果数并输出调试日志。
- `BaseQuery.buildSpecification()` 每次调用都会执行 `addSpec()`；不要把同一个查询对象反复构建，或在子类中保证 `addSpec()` 幂等，否则条件可能重复追加。
- `ReadableService.findByPage(pageNumber, pageSize, Sort.Direction)` 未提供排序属性，Spring Data 构造分页请求时会抛出 `IllegalArgumentException`；应改用带 `Sort` 或属性名参数的其它重载。
- `SnowflakeIdentifierGenerator` 仅接受 `Long`、`String` 主键，其它类型在 Hibernate 映射阶段抛出 `HibernateException`；多节点部署必须为每个节点设置不同的 worker/datacenter 系统属性，否则默认值 `1` 会导致 ID 冲突风险。
- `BaseIdEntity.equals` 要求对象为同一具体类型且主键非空；新建实体主键为 `null` 时按对象身份比较，放入 `Set` 或作为缓存键时需注意。
- 审计人直接取 `SecurityUtils.getAccountOptional()`，未过滤匿名认证；若上下文中存在 `AnonymousAuthenticationToken`，可能写入 `anonymousUser`。需要更严格语义时应自定义 `AuditorAware`。
- `SuffixUnderscoreNamingStrategy` 保留蛇形转换并给所有物理列名追加 `_`，包括审计字段列；表名仍做蛇形转换，但不会追加 `_`。该策略目前未在任何自动配置中使用，启用前需确认现有数据库表结构。
- 本模块只提供查询与实体抽象，不负责 `@EntityScan`、`@EnableJpaRepositories` 和数据库初始化；这些由业务模块声明。

## 相关文档

- [011-数据模块-基于雪花算法的 Hibernate 分布式主键生成器设计与实现](../../docs/blog/011.md)
- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)

两篇文章基于较早版本的代码，部分类名（如早期文章中的 `@SnowflakeIDGenerator`）和主键类型兼容范围与当前实现可能不同，行为以本模块源码为准。
