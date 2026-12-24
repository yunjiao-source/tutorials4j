# 统一认证授权服务

> 基于 Sa-Token OAuth2 的统一认证授权微服务，`artifactId` 为 `service-uaa`（`yunjiao-source.tutorials4j.service`）。

## 模块简介

`service-uaa` 是 `service` 聚合工程中的可执行 Spring Boot 服务，默认端口 `9802`。它承担登录、OAuth2/OIDC 授权、令牌签发与刷新、令牌撤销、客户端凭证、登录确认和注销等协议端点，同时提供当前用户权限码、OIDC 用户信息查询。

服务本身代码量较小，核心业务能力来自 `feature-upms-web`：OAuth2 客户端、用户、角色、权限、OIDC openid/unionid 身份均通过 UPMS 的 JPA 仓储读取；协议层直接委托 Sa-Token 的 `SaOAuth2ServerProcessor`。`assembly-resource-service-starter` 提供 Web、Sa-Token、缓存、Nacos、OpenAPI 等基础能力，`assembly-bus-amqp-starter` 提供 Spring Cloud Bus。

典型链路是：第三方应用携带 `client_id`、`redirect_uri`、`scope` 跳转 `/openapi/authorize`，未登录时渲染 `login.html`，需要授权时渲染 `confirm.html`，授权成功后回调换码；后端再通过 `/openapi/token`、`/openapi/refresh` 获取或刷新令牌，通过 `/accounts/userinfo` 获取受 scope 控制的用户信息。

## 核心功能

- OAuth2 授权入口 `/openapi/authorize`、令牌 `/openapi/token`、刷新 `/openapi/refresh`、撤销 `/openapi/revoke`、客户端令牌 `/openapi/client-token`、登录 `/openapi/doLogin`、确认 `/openapi/doConfirm`、注销 `/openapi/logout`，均直接调用 Sa-Token OAuth2 Server。
- 账户接口 `/accounts/codes` 返回当前 Sa-Token 会话权限码；`/accounts/userinfo` 返回 `sub`，并按 `profile`、`email`、`phone`、`role` scope 分字段返回 OIDC 用户信息。
- `/accounts/redirect-uri-and-code` 自行校验 `response_type`、登录态、客户端与 `redirect_uri`、scope 签约关系；需要用户确认且客户端未自动确认时返回业务码 `411`。
- 客户端数据来自数据库：`DatabaseSaOAuth2DataLoader` 按 `client_id` 读取 `ClientEntity` 并转换为 `SaClientModel`；openid/unionid 首次访问时生成并持久化。
- 密码模式由 `DefaultPasswordGrantTypeHandler` 处理，登录页提交由 `DefaultSaOAuth2DoLoginHandleFunction` 处理；统一调用 `AuthComponent` 校验账号状态、有效期、失败次数与密码。
- 登录成功/失败/注销发布 `AuthEvent`，事件包含 IP、IP 归属地和 User-Agent 解析出的平台与浏览器；`ip2region` 与 `toolkit-webmvc` 参与生成。
- 客户端创建时的默认值由 `OAuthInstanceInitializing` 注入，包括自动生成 `clientId`/`clientSecret`、访问令牌/刷新令牌/客户端令牌超时与数量上限、`isNewRefresh`。
- 角色与权限查询由 `DefaultStpInterface` 从 UPMS 数据库读取，并复用 `toolkit-sa-token` 的角色/权限缓存配置。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.service.uaa.UaaServiceApplication` | 启动类，`@SpringBootApplication`，组件扫描根为 `tutorials4j.service.uaa`。 |
| `...uaa.config.UaaServiceConfiguration` | 绑定属性、扫描 UPMS 实体与 JPA 仓储、注册 `BCryptPasswordEncoder` 与 profile scope handler。 |
| `...uaa.config.UaaServiceProperties` | 本模块唯一属性类，前缀 `tutorials4j.service.upms`，当前无字段。 |
| `...uaa.controller.OpenapiUaaController` | OAuth2/OIDC 开放协议端点，委托 `SaOAuth2ServerProcessor`。 |
| `...uaa.controller.AccountUaaController` | 权限码、OIDC userinfo、授权重定向地址查询。 |
| `...uaa.component.DatabaseSaOAuth2DataLoader` | 从数据库加载客户端，维护 OIDC openid/unionid。 |
| `...uaa.component.DefaultSaOAuth2DoLoginHandleFunction` | 登录页账号密码登录处理函数。 |
| `...uaa.component.DefaultPasswordGrantTypeHandler` | 密码模式 grant handler。 |
| `...uaa.component.DefaultSaOAuth2NotLoginViewFunction` / `DefaultSaOAuth2ConfirmViewFunction` | 未登录视图、授权确认视图，分别渲染 `login.html`、`confirm.html`。 |
| `...uaa.component.DefaultSaOAuth2ScopeHandlerInterface` | `profile` scope 处理器，向 access token 写入 `profile` 扩展数据。 |
| `...uaa.component.DefaultStpInterface` | 从 UPMS 权限/角色/用户仓储读取权限集合与角色集合。 |
| `...uaa.component.OAuthInstanceInitializing` | 启动后写入 Sa-Token OAuth2 策略函数及客户端默认值生成器。 |
| `...uaa.component.LoginEventCreatorComponent` | 构造登录事件并补充 IP、归属地、平台、浏览器。 |
| `src/main/resources/templates`、`static` | 登录页/确认页 Thymeleaf 模板及本地 CSS/JS；另引入 Bootstrap、jQuery WebJar。 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `UaaServiceConfiguration`（普通 `@Configuration`，非 `@AutoConfiguration`） | 被启动类组件扫描，无额外条件 | `@EnableConfigurationProperties(UaaServiceProperties.class)`；`@EntityScan("tutorials4j.feature.upms.entity")`；`@EnableJpaRepositories("tutorials4j.feature.upms.repository", repositoryBaseClass = QueryRepositoryImpl.class)`；`BCryptPasswordEncoder`；`DefaultSaOAuth2ScopeHandlerInterface`。 |
| `UaaServiceProperties` | 由上述配置类启用 | 绑定前缀 `tutorials4j.service.upms`；当前类为空，无实际绑定字段。 |
| `WebUpmsFeatureAutoConfiguration`（依赖 `feature-upms-web` 提供） | 依赖的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册 | 扫描 `tutorials4j.feature.upms.controller`，因此 UAA 同时装配 UPMS 的 REST 控制器；该自动配置本身不注册 UAA 业务 Bean。 |

### 自动配置注册

本模块 `src/main/resources` 下没有 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，也没有 `@AutoConfiguration` 类。启动入口是 `UaaServiceApplication`，由 `@SpringBootApplication` 组件扫描加载 `tutorials4j.service.uaa` 下的控制器、组件和配置类。

其余 Bean 由依赖的 starter 自动配置提供：`assembly-resource-service-starter` 聚合 Sa-Token、Spring MVC、缓存、Nacos、Actuator、OpenFeign 等；`assembly-bus-amqp-starter` 聚合 Spring Cloud Bus/AMQP；JPA 与数据源由 Spring Boot 自动配置，配置值来自 Nacos 的 `datasource.yaml`、`jpa.yaml`。

### 覆盖与关闭

- 本模块没有独立的功能开关或 `@ConditionalOnProperty`。`UaaServiceProperties` 当前为空，不能通过新增属性关闭功能。
- OAuth2 授权码、隐式、密码、客户端凭证模式由 Sa-Token 属性控制；仓库示例 `docs/nacos/service-uaa.yaml` 中四项均为 `true`，可在 Nacos 中改为 `false` 关闭对应模式。
- 客户端是否需要用户手动确认由客户端实体 `isAutoConfirm` 决定；为 `false` 且尚未授权时，`/accounts/redirect-uri-and-code` 返回业务码 `411`。
- 登录视图、确认视图、登录处理函数、密码 grant handler、scope handler 都通过 `@Component`/`@Bean` 注册，未加 `@ConditionalOnMissingBean`；替换实现需移除或覆盖对应组件，并同步调整 `OAuthInstanceInitializing` 中的策略赋值。
- 访问控制由 `toolkit-sa-token` 过滤器/拦截器决定；仓库示例 `docs/nacos/security.yaml` 将 `/openapi/**` 放入排除列表，并启用 `logging`、`sameToken` 策略。生产环境应结合网关和该配置确认 `/accounts/**`、`/openapi/**` 的保护范围。

## 配置项

本模块自有配置仅 `UaaServiceProperties`：前缀 `tutorials4j.service.upms`，当前**没有任何字段**。下表同时列出 `application.yml`、依赖模块属性及 Nacos 示例中的关键项；标“示例”的值来自 `docs/nacos/`，不代表框架默认值。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9802` | 服务端口，见 `application.yml`。 |
| `server.shutdown` | String | `graceful` | 优雅停机。 |
| `spring.application.name` | String | `service-uaa` | 服务名，用于 Nacos 配置与发现。 |
| `spring.config.import` | List | 见下文 | 导入 Nacos `common` 组的环境、基础、监控、日志、数据源、JPA、Redis、消息、缓存、安全、XXL-JOB、IP 归属地配置及 `service-uaa.yaml`。 |
| `spring.cloud.nacos.discovery.server-addr` | String | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` | Nacos 地址，可用环境变量覆盖。 |
| `spring.cloud.nacos.discovery.{namespace,group,username,password}` | String | `${TUTORIALS4J_NACOS_NAMESPACE:public}`、`DEFAULT_GROUP`、`nacos`、`nacos` | 命名空间、分组与认证信息。 |
| `tutorials4j.service.upms.*` | — | — | 本模块属性类为空，无可绑定字段；不要按其他 UPMS 配置前缀推断。 |
| `tutorials4j.feature.upms.account-expire` | Duration | `90d` | UPMS 账号默认有效期（`UpmsFeatureProperties`）。 |
| `tutorials4j.feature.upms.credentials-expire` | Duration | `90d` | UPMS 凭证默认有效期。 |
| `tutorials4j.feature.upms.max-login-fail-count` | Integer | `5` | 登录失败次数上限。 |
| `tutorials4j.feature.upms.clear-auth-history.{data-expired,max-loop-count,max-size-pre-loop}` | Duration/int/int | `90d` / `10` / `999` | 认证历史数据保留时长、单次清理最大循环次数、每轮最大条数。 |
| `tutorials4j.toolkit.security.sa-token.permission.{role-key-prefix,role-key-expired,user-key-prefix,user-key-duration}` | String/Duration | `satoken:role-find-permission:` / `30m` / `satoken:user-find-role:` / `30m` | `DefaultStpInterface` 使用的权限/角色缓存配置。 |
| `tutorials4j.toolkit.security.sa-token.filter.*` | Object | 见 `toolkit-sa-token` | 过滤器包含/排除 URL、白名单/黑名单与鉴权策略；示例启用 `logging`、`sameToken`，排除 `/openapi/**`。 |
| `sa-token.oauth2-server.enable-{authorization-code,implicit,password,client-credentials}` | boolean | 示例均为 `true` | Sa-Token OAuth2 模式开关，第三方属性。 |
| `sa-token.{jwt-secret-key,timeout,active-timeout,is-concurrent,is-share,token-style}` | String/int/boolean | 示例 `jwt-secret-key` 明文、`-1`、`-1`、`true`、`false`、`uuid` | Sa-Token 与 JWT 配置；示例中的密钥为明文，生产必须替换。 |
| `spring.datasource.*` | Object | 示例 MySQL `127.0.0.1:3306/tutorials4j` | Spring Boot 数据源，来自 Nacos `datasource.yaml` 示例。 |
| `spring.jpa.*` | Object | 示例 `ddl-auto: update`、`open-in-view: false` | Spring Data JPA 配置，来自 Nacos `jpa.yaml` 示例。 |
| `spring.data.redis.*` | Object | 示例 `localhost:6379`、db `4` | Spring Data Redis，来自 Nacos `redis.yaml` 示例。 |
| `spring.rabbitmq.*` | Object | 示例 `localhost:5672` | Spring Cloud Bus 所需 RabbitMQ，来自 Nacos `mq.yaml` 示例。 |

## 快速开始

### 启动方式与前置条件

前置条件：JDK 21；Nacos 中提供上述 `common` 组配置与 `service-uaa.yaml`；按需启动 MySQL、Redis、RabbitMQ。Spring Boot、Spring Cloud、Sa-Token 版本由父工程管理（根工程示例为 Spring Boot 4.2.0、Spring Cloud 2026.0.0、Sa-Token 1.46.0）。

```bash
# 仓库根目录，Windows 使用 mvnw.cmd
./mvnw -pl service/service-uaa -am spring-boot:run
```

对外路径：本地直连为 `http://localhost:9802`；仓库 Nacos 示例的网关将 `/api/uaa/**` 以 `StripPrefix=2` 转发到本服务。

### 最简配置

`service/service-uaa/src/main/resources/application.yml` 的最小可用形态如下（Nacos 文件均为 `optional:`，本地无 Nacos 时不会阻断启动，但数据源/Redis 等缺失会导致相关功能不可用）：

```yaml
server:
  port: 9802
  shutdown: graceful

spring:
  application:
    name: service-uaa
  config:
    import:
      - optional:nacos:environment.yaml?group=common
      - optional:nacos:base.yaml?group=common
      - optional:nacos:management.yaml?group=common
      - optional:nacos:logger.yaml?group=common
      - optional:nacos:datasource.yaml?group=common
      - optional:nacos:jpa.yaml?group=common
      - optional:nacos:redis.yaml?group=common
      - optional:nacos:mq.yaml?group=common
      - optional:nacos:cache.yaml?group=common
      - optional:nacos:security.yaml?group=common
      - optional:nacos:xxl-job.yaml?group=common
      - optional:nacos:ip2region.yaml?group=common
      - optional:nacos:${spring.application.name}.yaml?group=service
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
```

## 依赖关系

- 工程内：`feature-upms-web`（用户/角色/权限/客户端/OIDC 能力与 UPMS 控制器）、`assembly-resource-service-starter`（Web、Sa-Token、缓存、Nacos、Actuator、OpenFeign）、`assembly-bus-amqp-starter`（Spring Cloud Bus/AMQP）、`toolkit-ip2region`（IP 归属地）。
- 第三方：`sa-token-oauth2`、`sa-token-jwt`、Sa-Token Spring Boot 4 Starter、Redis Template 集成；WebJar 的 `webjars-locator-lite`、`bootstrap`、`jquery`。
- 框架版本由根 POM 统一管理，本模块版本使用 `${revision}`。

## 注意事项与扩展

- `UaaServiceProperties` 是空类，位置与根 README 所述一致；若需增加服务级配置，必须自行添加字段，不能假设 UPMS 配置会自动绑定到该前缀。
- 因引入 `feature-upms-web`，UPMS 管理控制器会一并暴露；开放 `/openapi/**` 不代表 `/accounts/**` 或 UPMS 接口也应开放，网关/过滤器策略必须单独确认。
- `/accounts/codes` 未登录时返回空数组；`/accounts/userinfo` 依赖有效 access token，scope 不足时对应字段不会填充。授权码换令牌、密码模式、客户端凭证模式均由 Sa-Token 校验。
- 登录与密码模式在密码校验前后都会发布 `AuthEvent`；事件发布依赖 `SpringUtils.getApplicationContext()`，异步/远程消费能力需结合 `assembly-bus-amqp-starter` 与 Nacos 消息配置确认。
- OAuth2 视图函数、grant handler 与 `DefaultStpInterface` 均为无条件的 Spring Bean，替换时需要显式处理 Bean 冲突与 `OAuthInstanceInitializing` 中的策略覆盖。
- 仓库 Nacos 示例的 `service-uaa.yaml` 包含明文 `sa-token.jwt-secret-key`；上线前应改为受管密钥，并确认 `docs/nacos/<service>.yaml` 内容与生产 Nacos 一致。

## 相关文档

暂无。
