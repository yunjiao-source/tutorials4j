# 统一权限服务模块

> `feature-upms-service`：UPMS 业务服务、JPA Specification 查询与 Repository 持久化层，负责用户、角色、菜单、组织、权限、客户端、认证历史和 OIDC 身份的业务规则。

## 模块简介

`feature-upms-service` 位于 `feature-upms-entity` 之上，提供基于 Spring Data JPA 的 Repository、Service 与动态查询条件。它不包含 Controller、DTO、Entity 或自动配置扫描范围之外的功能，供 `feature-upms-component`、`feature-upms-web` 和直接使用 UPMS 实体的服务（如 `service-uaa`、`service-gateway`）复用。

服务层承担了实体模型之外的关键业务规则：用户创建时随机密码与加密、账号/凭证过期时间补全；角色与用户、权限、菜单、组织的覆盖式关联维护；客户端创建/更新时的默认值扩展回调；认证历史写入与过期清理；OIDC 身份的并发绑定；以及基于 Specification 的条件分页与批量查询。

模块同时声明了 `META-INF/tutorials4j/json-type-white-list.conf`，把 `ClientEntity` 加入 JSON 类型白名单，供 `toolkit-json` 的反序列化类型检查使用。

## 核心功能

- `UserService`：创建用户时密码为空则生成 6 位字母随机密码，随后统一用 `PasswordEncoder` 加密；`accountExpireAt`、`credentialsExpireAt` 为空时按 `UpmsFeatureProperties` 补全；提供按用户名查询、用户模型缓存查询、角色集合覆盖维护、更新与删除。
- `UserService.findUserModelByUserName` 使用 `@Cacheable("upms-user")` 缓存 `UserModel`；`UserService.findByUsername` 找不到时抛出 `ACCOUNT_NOT_FOUND`。
- `RoleService`：角色 CRUD；`addPermissions` 按权限编码覆盖权限，`addMenus`、`addOrganizes` 按主键覆盖菜单/组织，找不到的编码或主键被忽略；`findByCode` 不存在时抛出 `ROLE_NOT_FOUND`。
- `MenuService`：菜单 CRUD；创建时按非空 `parentId` 查询并绑定父菜单；提供角色、直接子菜单查询，`findRouter` 只查启用且非 `button` 的菜单，`findAllValid` 只查启用菜单。
- `OrganizeService`：组织 CRUD；创建时绑定父组织；删除前统计 `parentId` 等于当前主键的下级组织，存在则抛出 `ORGANIZE_HAS_CHILDREN_REMOVE_FAIL`；提供根组织、子组织、关联角色与启用组织查询。
- `PermissionService`：权限 CRUD、关联角色查询；`ClientService`：客户端 CRUD，创建/更新后调用 `UpmsFeatureManager.getInstance().setClientEntityDefaultValue`，并按 `clientId` 查询。
- `ClientRepository.findByClientId` 使用 `@Cacheable("upms-client")`；`UserRepository.findWithRolesByUsername` 用 `left join fetch` 预加载角色；`AuthHistoryRepository`、`OrganizeRepository` 用 `@EntityGraph` 预加载用户/父组织。
- `AuthHistoryService`：从 `AuthEvent` 写入认证历史，仅当关联用户存在时保存；`clearExpireData` 按 `clearAuthHistory.dataExpired` 构建过期条件，按 `createdTime` 倒序取 `maxSizePreLoop` 条主键后批量删除，返回删除条数。
- `OidcUserIdentityService`：`createOpenId`/`createUnionId` 校验 DTO 后写入身份记录；两个方法都标注 `@RedisLockable`（前缀分别为 `openid:`、`unionid:`，过期 5000ms）并叠加 `synchronized`、`@Transactional`。
- 8 个 Service 均实现 `BaseService`，复用 `fetchById`、`findAll(query)`、`findByPage(query, pageable)`、`count(query)` 等通用能力；7 个 Query 通过 `addSpec` 把条件以 AND 组合。
- `ServiceUpmsFeatureAutoConfiguration` 启用异步、缓存，扫描 `tutorials4j.feature.upms.service` 并注册 `UpmsFeatureProperties`。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `service.UserService` | 用户创建、更新、删除、按用户名查询、用户模型缓存、角色关联 |
| `service.RoleService` | 角色 CRUD、权限/菜单/组织关联、按编码查询 |
| `service.MenuService` | 菜单 CRUD、父子绑定、角色/子菜单查询、路由与启用菜单查询 |
| `service.OrganizeService` | 组织 CRUD、父组织绑定、下级删除保护、根/子组织与角色查询 |
| `service.PermissionService` | 权限 CRUD、关联角色查询 |
| `service.ClientService` | 客户端 CRUD、默认值扩展回调、按 `clientId` 查询 |
| `service.AuthHistoryService` | 从认证事件写历史、过期历史批量清理 |
| `service.OidcUserIdentityService` | OpenID/UnionID 身份创建与并发保护 |
| `service.*Query` | `UserQuery`、`RoleQuery`、`MenuQuery`、`OrganizeQuery`、`PermissionQuery`、`ClientQuery`、`AuthHistoryQuery` |
| `service.*Specification` | 与 Query 配套的 JPA Specification 工厂 |
| `repository.*Repository` | 8 个 Spring Data Repository，含预加载查询、按编码/用户名查询与分页重写 |
| `autoconfigure.ServiceUpmsFeatureAutoConfiguration` | 自动配置：异步、缓存、组件扫描、配置属性注册 |
| `META-INF/tutorials4j/json-type-white-list.conf` | JSON 反序列化白名单，当前包含 `tutorials4j.feature.upms.entity.ClientEntity` |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ServiceUpmsFeatureAutoConfiguration` | 模块依赖存在且 `AutoConfiguration.imports` 被 Spring Boot 加载；类上无 `@ConditionalOn*` | `@EnableAsync`、`@EnableCaching`、`@ComponentScan("tutorials4j.feature.upms.service")`、`@EnableConfigurationProperties(UpmsFeatureProperties.class)` |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中仅注册：

```text
tutorials4j.feature.upms.autoconfigure.ServiceUpmsFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有配置开关。可以按 Spring Boot 标准方式通过 `spring.autoconfigure.exclude` 排除 `ServiceUpmsFeatureAutoConfiguration`，或使用自定义配置替换同名 Bean（例如自定义 `PasswordEncoder`、`CacheManager`）。`UpmsFeatureProperties` 由本模块自动注册，配置值可在 yaml/Nacos 覆盖；`UpmsFeatureManager.setClientEntityDefaultValue` 是可替换的客户端默认值扩展点，默认实现为空操作。

## 配置项

本模块自身没有 `@ConfigurationProperties` 或 `@Value`，但自动配置会注册 `feature-core` 的 `UpmsFeatureProperties`。服务层实际读取以下配置：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.feature.upms.account-expire` | `Duration` | `90d` | 创建用户时补全 `accountExpireAt` |
| `tutorials4j.feature.upms.credentials-expire` | `Duration` | `90d` | 创建用户时补全 `credentialsExpireAt` |
| `tutorials4j.feature.upms.clear-auth-history.data-expired` | `Duration` | `90d` | 认证历史过期阈值，`clearExpireData` 删除 `createdTime` 早于当前时间减该值的记录 |
| `tutorials4j.feature.upms.clear-auth-history.max-size-pre-loop` | `int` | `999` | `clearExpireData` 单批查询和删除的主键数量 |

完整配置清单（含 `max-login-fail-count`、`clear-auth-history.max-loop-count`）见 `feature-core` 的 README。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-upms-service</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块没有必填 yaml，自动配置会注册配置属性并使用默认值。以下为可选覆盖示例：

```yaml
tutorials4j:
  feature:
    upms:
      account-expire: 90d
      credentials-expire: 90d
      clear-auth-history:
        data-expired: 90d
        max-size-pre-loop: 999
```

宿主还需提供 JPA 实体/Repository 扫描与 `PasswordEncoder` Bean；本工程参考实现：

```java
@EntityScan(basePackages = "tutorials4j.feature.upms.entity")
@EnableJpaRepositories(
    basePackages = "tutorials4j.feature.upms.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
```

`UserService`、`AuthComponent` 依赖 `PasswordEncoder`；OIDC 身份创建依赖 Redis 与缓存锁；`@Cacheable` 需要可用的 `CacheManager`（本工程使用 Redis 缓存）。

## 依赖关系

```text
toolkit-cache-redis ─┐
                     ├─ feature-upms-service ─┬─ feature-upms-component ── feature-upms-web
feature-upms-entity ─┘                        └─ service-gateway
```

`feature-upms-service` 依赖 `feature-upms-entity`、`toolkit-cache-redis`；`feature-upms-component`、`feature-upms-web` 依赖服务模块；`service-gateway` 直接依赖服务模块读取用户与客户端数据；`feature-upms-api` 只依赖实体模块。

## 注意事项与扩展

- 本模块没有 `@Transactional` 覆盖所有写操作：`create` 方法未显式标注事务，但 `Repository.save` 自身具备事务；`update`、`delete`、关联维护和 `AuthHistoryService` 写入/清理均标注 `@Transactional(rollbackFor = Exception.class)`。
- 更新采用 `BeanUtils.copyProperties` 整体复制，未提供的可选字段会被置空，不是局部更新；菜单、组织更新不会按 DTO 的 `parentId` 重新绑定父节点。
- `UserService.create`/`update` 只复制 `UserUpdateDTO` 的 `organizeId`；源码中未按该标识查询 `OrganizeEntity` 并设置 `UserEntity.organize`，且 `organizeId` 字段映射为只读列，实际维护组织关联时需要额外处理。
- `@Cacheable` 只有读缓存，没有对应的 `@CacheEvict`；用户模型和客户端缓存会一直使用到缓存 TTL 到期，更新或删除后可能读到旧值，需要在宿主配置 TTL 或增加失效逻辑。
- OIDC 身份创建依赖 Redis 锁与 DTO 校验；`@RedisLockable` 的前缀、key、过期时间均在注解中硬编码（5000ms），修改锁语义需改源码或扩展服务。
- 列表查询默认最多返回 `DefaultConsts.MAX_JPA_FIND_COUNT_BY_QUERY`（4000）条；可通过 `BaseQuery.queryLimit(int)` 或 `noQueryLimit()` 调整，分页查询由 `Pageable` 控制。
- 查询条件全部通过 `AND` 组合；`PermissionQuery.description` 当前未加入过滤条件，`UserQuery.name` 模糊匹配的是用户姓名而不是用户名。
- `AuthHistoryService.createByAuthEvent` 找不到用户时静默忽略；`clearExpireData` 先按主键投影查询再批量删除，删除依赖仓储的 `deleteAllByIdInBatch`。
- 实体、查询均未附带租户字段或租户过滤逻辑，多租户行为由宿主的 Hibernate、数据源和缓存配置决定。
- 扩展点：`UpmsFeatureManager.setClientEntityDefaultValue` 可在服务启动时替换；`ConverterUtils.getInstance().convertUserEntity` 是可替换函数；`OidcUserIdentityService` 的锁和事务边界可按需封装为新的服务。

## 相关文档

- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
- [036-缓存模块-基于 Redis 自定义缓存锁的设计与实现](../../docs/blog/036.md)
