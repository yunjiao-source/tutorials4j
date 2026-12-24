# 统一权限实体模块

> `feature-upms-entity`：UPMS 域的用户、组织、角色、权限、菜单、客户端、认证历史与 OIDC 身份实体，以及 DTO/VO、枚举、错误码和转换工具。

## 模块简介

`feature-upms-entity` 是统一权限管理系统的数据模型层。它不定义 Service、Controller 或 Repository，也没有自动配置，只提供 JPA 实体、查询/传输/视图对象与少量模型工具，供 `feature-upms-service`、`feature-upms-api`、`feature-upms-web` 复用。

实体覆盖四条主线：账户与组织（`UserEntity`、`OrganizeEntity`）、授权模型（`RoleEntity`、`PermissionEntity`、`MenuEntity`）、OAuth2 客户端（`ClientEntity`），以及认证审计与 OIDC 身份（`AuthHistoryEntity`、`OidcUserIdentityEntity`）。`UpmsEntity` 统一提供 `enabled`、`reserved` 及删除保护；用户实体直接继承 `BaseEntity` 并独立维护 `reserved`。

模型层通过 `*DTO` 接收创建/更新参数，通过 `*VO` 输出视图，并提供 `of`、`withOrganize`、`withUser`、`withParent`、`toTree` 等转换方法。`UpmsFeatureManager`、`ConverterUtils`、`DefaultScopes` 与 `UpmsFeatureConsts` 则分别提供客户端默认值扩展、用户模型转换、OIDC scope 描述和缓存名称常量。

## 核心功能

- 定义 8 个业务实体：`UserEntity`、`OrganizeEntity`、`RoleEntity`、`PermissionEntity`、`MenuEntity`、`ClientEntity`、`AuthHistoryEntity`、`OidcUserIdentityEntity`，对应表名与索引/唯一约束均由 JPA 注解声明。
- `UpmsEntity` 为角色、菜单、组织、权限、客户端提供 `enabled`、`reserved`，`prePersist` 默认 `enabled=yes`、`reserved=no`，`preRemove` 拒绝删除 `reserved=yes` 的数据。
- `UserEntity` 映射 `upms_user`：`username` 唯一且非空，`status` 建索引；通过 `upms_user_role` 关联角色，通过 `organize_id` 关联组织；`password`、时区、语言、账户/凭证过期时间等字段完整。
- `RoleEntity` 映射 `upms_role`：`code` 唯一，维护 `upms_role_permission`、`upms_role_menu`、`upms_role_organize` 三张关联表，并反向映射 `users`。
- `MenuEntity`、`OrganizeEntity` 通过 `parent` 构成树，`children` 分别按 `path ASC`、`ordered ASC` 排序；`prePersist`/`preUpdate` 自动计算 `fullTitle`、`fullName`。
- `PermissionEntity` 映射 `upms_permission`，`code` 唯一；`ClientEntity` 映射 `upms_client`，`client_id` 唯一，授权范围、回调地址、grant_type 通过 `ListAttributeConverter` 存为字符串。
- `ClientEntity.prePersist` 自动补全空 `clientSecret`（UUID）、`isAutoConfirm=no` 及三个授权集合；`AuthHistoryEntity` 关联用户并记录 IP、地区、平台、浏览器、`AuthStatus` 与认证时间。
- `OidcUserIdentityEntity` 以 `(user_id, client_id)`、`(user_id, subject_id)` 双唯一约束保存 openid/unionid 身份及 `MapAttributeConverter` 扩展属性。
- 提供 `DefaultScopes` 枚举（`openid`、`unionid`、`profile`、`email`、`address`、`phone`、`role`、`offline_access`）及 scope 名称/描述查询。
- 提供 `UpmsFeatureErrorCode` 错误码、`ZoneIdConverter`、`ConverterUtils`、`UpmsFeatureManager`、`UpmsFeatureConsts` 等模型工具。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.feature.upms.entity.UpmsEntity` | 通用基类：`enabled`、`reserved`、默认值、保留数据删除保护 |
| `UserEntity` / `OrganizeEntity` | 用户与组织；用户关联组织与角色，组织通过父级组成树 |
| `RoleEntity` / `PermissionEntity` / `MenuEntity` | 角色、权限、菜单及其多对多关联，菜单支持树与路由元信息 |
| `ClientEntity` | OAuth2 客户端配置，含 secret、scope、回调、grant_type、Token 配置与默认值回调 |
| `AuthHistoryEntity` / `OidcUserIdentityEntity` | 认证历史与 OIDC 身份，二者继承 `BaseIdEntity` 而非 `BaseEntity` |
| `entity.MenuType` / `OrganizeCategory` | 菜单类型（link/embedded/catalog/button/menu）、组织分类（company/department） |
| `model.UserCreateDTO` / `UserUpdateDTO` / `UserVO` | 用户参数与视图；`UserVO` 不含密码、角色与网站字段 |
| `model.RoleCreateDTO` / `RoleUpdateDTO` / `RoleVO` | 角色参数与视图；`RoleUpdateDTO.status` 在实体中无对应字段 |
| `model.MenuDTO` / `MenuVO`、`OrganizeDTO` / `OrganizeVO` | 菜单/组织参数与视图，支持 Hutool `Tree` 转换 |
| `model.PermissionCreateDTO` / `PermissionUpdateDTO` / `PermissionVO` | 权限参数与视图 |
| `model.ClientCreateDTO` / `ClientUpdateDTO` / `ClientVO` | 客户端参数与视图，`ClientVO` 包含 `clientSecret` 字段 |
| `model.AuthHistoryVO` | 认证历史视图，`withUser` 可填充关联用户 |
| `model.DefaultScopes`、`OidcUserOpenIdCreateDTO`、`OidcUserUnionIdCreateDTO` | OIDC scope 与身份创建参数 |
| `model.LoginView` / `ConfirmView` | OAuth2 登录页、授权确认页视图记录 |
| `exception.UpmsFeatureErrorCode`、`util.ZoneIdConverter`、`util.ConverterUtils` | 错误码、时区转换器、用户实体到 `UserModel` 的转换单例 |
| `UpmsFeatureManager`、`UpmsFeatureConsts` | 客户端默认值回调管理器、缓存名称常量 |

## 自动配置

### 自动配置类

本模块没有 `@AutoConfiguration` 类，也没有 `@Component`。实体通过宿主的 JPA 扫描注册，DTO/VO 与工具类按需直接实例化。

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| （无） | — | — |

### 自动配置注册

`src/main/resources` 下不存在 `AutoConfiguration.imports`、`spring.factories`、`Mapper XML` 或 SQL 文件。当前工程由 `service-uaa`、`service-gateway` 通过 `@EntityScan("tutorials4j.feature.upms.entity")` 扫描本模块实体。

### 覆盖与关闭

本模块无自动配置可关闭。实体默认值与删除保护可被覆盖：创建时显式提供 `enabled`、`reserved` 即可覆盖默认值；若需要自定义删除保护行为，需要在业务层避免删除 `reserved=yes` 的数据，或修改实体映射。`UpmsFeatureManager` 的 `setClientEntityDefaultValue` 是公开的可替换 Consumer，默认实现为空操作，当前由 `service-uaa` 的 `OAuthInstanceInitializing` 注册默认逻辑。

## 配置项

本模块没有 `@ConfigurationProperties`、`@Value` 或自定义配置项。运行期只依赖标准 JPA/数据源配置（如 `spring.jpa.*`、数据源与 Hibernate 多租户配置），这些配置由宿主工程或 `toolkit-data-hibernate` 提供。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| （无自有配置项） | — | — | 仅使用标准 Spring Data JPA 配置 |

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-upms-entity</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块不需要 yaml。宿主的 Spring Boot 应用必须完成实体扫描；当前工程的做法是：

```java
@EntityScan(basePackages = "tutorials4j.feature.upms.entity")
@EnableJpaRepositories(
    basePackages = "tutorials4j.feature.upms.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
```

Maven 依赖会带上 `feature-core` 与 `toolkit-data-hibernate`，数据库连接、Hibernate 命名策略和 DDL 策略由宿主统一配置。

## 依赖关系

```text
feature-core ─┐
              ├─ feature-upms-entity ─┬─ feature-upms-service ─┬─ feature-upms-component ── feature-upms-web
toolkit-data-hibernate ──┘            └─ feature-upms-api      └─ service-gateway / service-uaa（直接使用实体）
```

`feature-upms-service` 与 `feature-upms-api` 直接依赖本模块；`feature-upms-component`、`feature-upms-web` 通过 Service 间接依赖。

## 注意事项与扩展

- 本模块无自动配置，实体扫描和 Repository 扫描必须由宿主完成，否则会出现实体未注册或 Repository 未创建。
- `UpmsEntity`、`UserEntity`、`BasicEntity` 的 `preRemove` 对 `reserved=yes` 的数据抛出 `DataErrorCode.RESERVED_DATA_CAN_NOT_REMOVE`；删除前请确认数据可删。
- `AuthHistoryEntity`、`OidcUserIdentityEntity` 继承 `BaseIdEntity`，因此没有 `BaseEntity` 的 `@Version`、审计字段和 `prePersist`/`preRemove` 生命周期回调；`createdTime`、`createTime` 由服务层手动赋值。
- `ClientEntity.prePersist` 只在插入时执行；更新时不会自动重新生成 `clientSecret`。`ClientService` 会在创建和更新时调用 `UpmsFeatureManager` 回调，扩展默认值应注册该 Consumer。
- `ClientVO` 显式包含 `clientSecret`，对外返回客户端视图时需结合接口鉴权控制敏感字段暴露。
- `UserVO.of` 只复制实体属性，不填充 `organize`；分页查询使用 `UserVO.withOrganize` 才填充所属组织，其他接口该字段为 `null`。
- `RoleUpdateDTO` 的 `status` 字段在 `RoleEntity` 中不存在，复制时不会持久化，接口描述也明确提示该值不会保存。
- `DefaultScopes.getScopeNames` 的索引只包含 `isDefault=false` 的 scope，`openid`、`unionid` 虽在枚举中但不会通过该索引返回描述；需要完整枚举值时使用 `getAllScopes` 或直接遍历枚举。
- 实体未声明租户字段或租户过滤注解，租户隔离依赖数据层与连接层配置，而不是本模块的 JPA 映射。
- 本模块没有建表 SQL，表结构以 JPA 注解和宿主的 DDL 策略为准。

## 相关文档

- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
