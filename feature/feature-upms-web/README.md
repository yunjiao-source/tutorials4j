# 统一权限管理 Web 模块

> `feature-upms-web`：UPMS 的 REST 接口层，提供用户、角色、菜单、组织、权限、OAuth2 客户端与认证历史的增删改查、关联维护、树形及分页接口。

## 模块简介

`feature-upms-web` 是 UPMS 四层结构（entity / service / component / web）中的 Web 层，只有七个 REST Controller 和一个自动配置类。它不定义实体、DTO、Repository 或业务规则，Controller 通过构造器注入 `feature-upms-service` 的业务 Service；模块依赖 `feature-upms-component`，因此会传递引入 `feature-upms-service`、`feature-bus-event` 与 `toolkit-xxl-job`。

自动配置通过 `@ComponentScan("tutorials4j.feature.upms.controller")` 注册控制器。接口统一使用 Jakarta Validation、`Pageable`、`PagedModel` 与 springdoc 注解；查询不到实体通常由服务层抛出错误码异常并映射为 422，请求体校验失败为 400，同样依赖宿主全局异常处理。本工程的主要宿主是 `service-uaa`。

## 核心功能

- `UserUpmsController`（`/upms/users`）：`POST` 创建（201）、`PUT/DELETE/GET /{user-id}`、`GET /by-username/{username}`、`GET/PUT /{user-id}/roles`、`GET /page`。创建时 `username` 必填，密码为空会生成 6 位随机字母密码后加密保存，账号/凭证有效期未提供时按配置补全；按用户名查询不存在抛 `ACCOUNT_NOT_FOUND`。
- `RoleUpmsController`（`/upms/roles`）：角色 CRUD、`GET /{role-id}/permissions|menus|organizes` 与对应的 `PUT` 覆盖式维护、`GET /page`。关联维护使用 `Set<String>` 查询/表单参数（逗号分隔）而非 JSON 请求体；`RoleUpdateDTO.status` 当前无实体字段，会被忽略。
- `MenuUpmsController`（`/upms/menus`）：菜单 CRUD、`GET /{menu-id}/roles`、`GET /{menu-id}/children`、`GET /root`、`GET /router`、`GET /list`、`GET /count`、`GET /tree`、`GET /page`。`/root` 强制 `allRoot=yes` 并排除 `button`，`/router` 只强制排除 `button`；`/tree` 与列表不强制排除按钮或过滤启用状态。
- `OrganizeUpmsController`（`/upms/organizes`）：组织 CRUD、`GET /{organize-id}/roles`、`GET /{organize-id}/children`、`GET /root`、`GET /list`、`GET /tree`、`GET /page`。`/root` 强制根节点；删除前会检查是否存在下级组织，存在时拒绝删除。
- `PermissionUpmsController`（`/upms/permissions`）：权限 CRUD、`GET /{permission-id}/roles`、`GET /page`。分页查询的 `keyword` 对编码、名称、描述做 OR 模糊匹配，`description` 字段本身未参与过滤。
- `ClientUpmsController`（`/upms/clients`）：OAuth2 客户端 CRUD 与 `/page`。创建/更新会先执行 `UpmsFeatureManager` 中注册的客户端默认值初始化逻辑，再由实体回调补齐 `clientSecret`、`isAutoConfirm` 与授权集合等默认值。
- `AuthHistoryUpmsController`（`/upms/auth-histories`）：仅 `GET /page`，支持 `userId`、`username`、`userFullName`、`authStatusSet`、`createdTimeBegin`、`createdTimeEnd` 过滤，并通过 `AuthHistoryVO.withUser` 填充关联用户。
- 分页接口返回 `PagedModel`；用户分页通过 `UserVO.withOrganize` 填充所属组织，组织分页通过 `OrganizeVO.withParent` 填充直接父级；角色分页不包含权限、菜单与组织集合。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `controller.UserUpmsController` | 用户 CRUD、角色维护、按用户名查询与分页 |
| `controller.RoleUpmsController` | 角色 CRUD、权限/菜单/组织关联维护与分页 |
| `controller.MenuUpmsController` | 菜单 CRUD、角色/子菜单、根/路由/列表/计数/树/分页 |
| `controller.OrganizeUpmsController` | 组织 CRUD、角色、子组织、根/列表/树/分页 |
| `controller.PermissionUpmsController` | 权限 CRUD、关联角色与分页 |
| `controller.ClientUpmsController` | OAuth2 客户端 CRUD 与分页 |
| `controller.AuthHistoryUpmsController` | 认证历史分页查询 |
| `autoconfigure.WebUpmsFeatureAutoConfiguration` | 扫描 `tutorials4j.feature.upms.controller` |
| `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 注册上述自动配置 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `WebUpmsFeatureAutoConfiguration` | 模块在 classpath 且 `AutoConfiguration.imports` 被 Spring Boot 加载；类上没有 `@ConditionalOn*` | `@ComponentScan("tutorials4j.feature.upms.controller")`，注册七个 REST Controller；初始化后输出 trace 日志 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册：

```text
tutorials4j.feature.upms.autoconfigure.WebUpmsFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有配置开关或条件注解，可通过 `spring.autoconfigure.exclude` 排除 `WebUpmsFeatureAutoConfiguration`，或移除依赖。排除后仍会加载 `feature-upms-component`、`feature-upms-service` 各自的自动配置；本模块不提供 Controller 级替换开关，扩展时可新增 Controller 或覆盖同名 Bean。`@EnableCaching` 由 `feature-upms-service` 的自动配置提供，实体/Repository 扫描与 `PasswordEncoder` 需由宿主提供。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。接口行为依赖 `feature-core`/`feature-upms-service` 的属性，完整清单见[统一权限服务模块 README](../feature-upms-service/README.md)：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.feature.upms.account-expire` | `Duration` | `90d` | 创建用户时未提供 `accountExpireAt` 的补全时长 |
| `tutorials4j.feature.upms.credentials-expire` | `Duration` | `90d` | 创建用户时未提供 `credentialsExpireAt` 的补全时长 |
| `spring.jpa.*` | 多种 | Spring Boot 默认 | 宿主数据源、方言、DDL 与命名策略；实体和 Repository 需由宿主扫描 |
| 无自有配置项 | - | - | 本模块没有 `@ConfigurationProperties`、`@Value` 或开关 |

`feature-upms-service` 的 `upms-user`、`upms-client`、`upms-login-fail-counter` 等缓存与 `feature-upms-component` 的 XXL-JOB、登录失败计数配置由宿主决定；`UserService` 依赖的 `PasswordEncoder` 也需宿主提供。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-upms-web</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块没有必填 yaml。宿主需注册 UPMS 实体与 Repository，并提供 `PasswordEncoder`；本工程 `service-uaa` 的 `UaaServiceConfiguration` 使用如下配置和 `BCryptPasswordEncoder`：

```java
@EntityScan(basePackages = "tutorials4j.feature.upms.entity")
@EnableJpaRepositories(
    basePackages = "tutorials4j.feature.upms.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
class UpmsJpaConfiguration {
}
```

用户创建的可选有效期配置可由宿主覆盖：

```yaml
tutorials4j:
  feature:
    upms:
      account-expire: 90d
      credentials-expire: 90d
```

## 依赖关系

```text
feature-upms-entity ─┐
toolkit-cache-redis ─┴─ feature-upms-service ─┐
feature-bus-event ────────────────────────────┼─ feature-upms-component ─ feature-upms-web ─ service-uaa
toolkit-xxl-job ──────────────────────────────┘
```

`feature-upms-web` 只直接依赖 `feature-upms-component`，服务、实体、事件、缓存与调度能力通过传递依赖获得；`service-uaa` 引入本模块并提供认证/密码编码基础。`service-gateway` 直接依赖 `feature-upms-service` 读取用户，不经过 Web 模块。

## 注意事项与扩展

- `ClientUpmsController` 的路径变量名写为 `menu-id`，实际按客户端主键使用；这是源码中的命名，路径模板为 `/upms/clients/{menu-id}`，修改客户端接口时需保持与调用方一致。
- 用户角色、角色权限/菜单/组织维护的参数未标注 `@RequestParam`，Spring 按同名查询/表单参数绑定 `Set<String>`，需用逗号分隔单个参数传递，不能发送 JSON 请求体；未匹配到的编码/主键会被静默忽略并清空旧关联。
- 更新接口通过 `BeanUtils.copyProperties` 整体复制，DTO 中未提供的可选字段会变成 `null`；角色 `status` 没有实体字段，不会保存；客户端更新 DTO 不含 `clientId`、`clientSecret`。
- 菜单删除不检查子菜单或角色关联，也不会级联删除；组织删除会检查下级组织；两类删除都会受 `reserved=yes` 删除保护约束。
- `AuthHistoryUpmsController` 只查询，不提供创建或清理接口；认证历史由认证事件链路写入，过期清理由组件中的定时任务处理。
- 查询条件均为 AND 组合；`PermissionQuery.description` 当前未加入过滤条件。角色、用户等分页未显式排序，列表默认最多 4000 条。
- `OrganizeVO.toTree` 的 `disabled` 额外字段取 `YesNoEnum.isTrue(enabled)`，与字段名语义相反；组织树输出以实体模型源码为准。
- 控制器源码未声明 Sa-Token 权限注解，接口鉴权由宿主安全配置、网关或上游调用方决定；422/400 响应依赖全局异常处理。
- 创建用户依赖 `PasswordEncoder`，客户端创建依赖 `UpmsFeatureManager` 的默认值初始化逻辑与 `ClientEntity` 的持久化回调；扩展默认值时需同时确认这些扩展点，不能只改 Controller。

## 相关文档

- [030-Web模块-Spring Boot 验证与 OpenAPI 集成实战：从校验规则到文档生成](../../docs/blog/030.md)
- [068-公共模块-Spring Boot 全局异常处理与参数校验实战（上）：架构设计与响应封装](../../docs/blog/068.md)
