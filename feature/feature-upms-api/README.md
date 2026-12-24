# 统一权限接口模块

> `feature-upms-api`：通过 Spring HTTP Interface 声明 UPMS 用户查询客户端，供其他微服务远程获取用户视图。

## 模块简介

`feature-upms-api` 是 UPMS 的消费者接口模块，只包含一个 `@HttpExchange` 接口 `UpmsApiClient` 与一个自动配置类 `ApiUpmsFeatureAutoConfiguration`。它不依赖 Web MVC，也不包含 Controller；服务端实现由 `feature-upms-web` 提供，目标地址由宿主的 HTTP 服务分组配置决定。

接口定义了两个查询：按用户主键查询、按用户名查询，返回值均为 `feature-upms-entity` 的 `UserVO`。自动配置通过 `@ImportHttpServices(group = "upms", types = UpmsApiClient.class)` 注册客户端，因此调用方只需注入 `UpmsApiClient`，不需要手动构造 `RestClient` 或 `WebClient`。

该模块适合需要跨服务校验用户、获取登录用户信息或按用户名查询账户的微服务，例如本工程的 `service-test`。

## 核心功能

- 声明 `UpmsApiClient` 接口，使用 Spring 的 `@HttpExchange`、`@GetExchange` 声明远程调用。
- `getById(String id)`：请求 `GET upms/users/{id}`，返回 `UserVO`。
- `getByUsername(String username)`：请求 `GET upms/users/by-username/{username}`，返回 `UserVO`。
- `ApiUpmsFeatureAutoConfiguration` 使用 `@ImportHttpServices(group = HttpServicesConsts.GROUP_UPMS, types = UpmsApiClient.class)` 将该接口注册为 Spring HTTP Service 客户端。
- 自动配置仅记录一条 TRACE 日志，不创建其他 Bean，也不读取本模块自有配置。
- 两个方法均通过 `@PathVariable` 绑定路径参数，返回类型为实体模块的 `UserVO`，不包含密码字段。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `api.UpmsApiClient` | HTTP 接口客户端，定义按主键与按用户名查询用户 |
| `autoconfigure.ApiUpmsFeatureAutoConfiguration` | 自动配置，注册 `upms` 分组的 HTTP 服务客户端 |
| `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 注册 `ApiUpmsFeatureAutoConfiguration` |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ApiUpmsFeatureAutoConfiguration` | 模块在 classpath 且 `AutoConfiguration.imports` 被 Spring Boot 加载；类上没有 `@ConditionalOn*` | 通过 `@ImportHttpServices` 注册分组 `upms` 的 `UpmsApiClient` HTTP 客户端 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册：

```text
tutorials4j.feature.upms.autoconfigure.ApiUpmsFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有 `@ConfigurationProperties` 或开关；可用 `spring.autoconfigure.exclude` 排除自动配置，或直接不引入依赖。客户端目标地址由 Spring Boot HTTP Service Client 分组配置控制：本工程在 `docs/nacos/base.yaml` 中设置 `spring.http.serviceclient.upms.base-url: lb://service-uaa`。修改该配置即可切换目标服务，无需改动接口或自动配置。`group` 名称来自 `HttpServicesConsts.GROUP_UPMS`，固定为 `upms`。

## 配置项

本模块没有自有配置项。运行时依赖 Spring Boot HTTP Service Client 的分组配置以及 `toolkit-http-service` 的客户端请求拦截器：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.http.serviceclient.upms.base-url` | `String` | 无（模块未提供默认值） | `upms` 分组的基础地址；本工程配置为 `lb://service-uaa` |
| `spring.http.serviceclient.upms.*` | 多种 | 由 Spring Boot 定义 | 同一分组的其他 HTTP 客户端配置（如连接参数）由 Spring Boot 处理 |

`toolkit-http-service` 的 `ServiceHttpToolkitAutoConfiguration` 在 Servlet Web 应用中为所有分组的客户端追加 `HeaderAppendClientHttpRequestInterceptor`：写入 `SaSameUtil.SAME_TOKEN` 与 `X-Login-Id` 请求头。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-upms-api</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
spring:
  http:
    serviceclient:
      upms:
        base-url: lb://service-uaa
```

上述配置与 `docs/nacos/base.yaml` 一致，需要宿主具备 Spring Cloud LoadBalancer 与 Nacos 服务发现能力，才能解析 `lb://service-uaa`。若直接使用固定地址，可将 `base-url` 改为 `http://host:port`。

注入后可按如下方式使用：

```java
private final UpmsApiClient upmsApiClient;

UserVO user = upmsApiClient.getByUsername("admin");
```

## 依赖关系

```text
feature-upms-entity ─┐
                     ├─ feature-upms-api ── service-test
toolkit-http-service ┘
```

`feature-upms-api` 依赖 `toolkit-http-service`（提供 Spring HTTP Interface 基础依赖）和 `feature-upms-entity`（提供 `UserVO`）；本工程 `service-test` 引入并注入 `UpmsApiClient`。服务端对应实现位于 `feature-upms-web` 的 `UserUpmsController`。

## 注意事项与扩展

- 两个接口路径与 `feature-upms-web` 的 `UserUpmsController` 一致：`/upms/users/{user-id}`、`/upms/users/by-username/{username}`。
- 服务端在用户不存在时抛出 `ACCOUNT_NOT_FOUND`（HTTP 422，由全局异常处理器转换）；客户端调用需要按宿主约定处理非 2xx 响应。
- 自动配置没有条件开关，依赖存在即注册；如果未配置 `base-url`，客户端目标地址无法确定，需在宿主保证配置存在。
- 超时、重试、负载均衡、认证等由宿主 HTTP 客户端和 LoadBalancer 配置决定，本模块不提供默认策略。
- `spring.http.serviceclient.upms.base-url` 属于 Spring Boot 标准分组配置，不是本模块的自定义属性；若 Spring Boot 版本升级导致配置键变化，需要同步修改宿主配置。
- 该接口只提供查询能力，没有分页、角色、权限等远程接口；扩展时可在 `UpmsApiClient` 增加方法，但需要服务端同步提供对应 Controller。
- `toolkit-http-service` 的拦截器依赖 Sa-Token 的 `SaSameUtil` 与当前登录上下文；没有应用的认证基础设施时，请求头可能为空，需确认服务端鉴权策略。

## 相关文档

暂无。
