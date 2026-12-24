# 基础功能接口模块

> `feature-basic-api`：通过 Spring HTTP Interface 声明基础功能远程客户端，供其他微服务按字典类型主键或编码查询字典数据。

## 模块简介

本模块是基础功能的消费者接口层，只包含一个 `@HttpExchange` 接口 `BasicApiClient` 与一个自动配置类 `ApiBasicFeatureAutoConfiguration`。它不依赖 Web MVC，也不包含 Controller；服务端实现由 [feature-basic-web](../feature-basic-web/README.md) 的 `DictTypeBasicController` 提供，目标地址由宿主的 HTTP 服务分组配置决定。

`BasicApiClient` 使用 `@GetExchange` 声明两个查询方法，返回值均为实体模块的 `DictDataVO`。自动配置通过 `@ImportHttpServices(group = "basic", types = BasicApiClient.class)` 注册客户端，调用方直接注入接口即可，无需自行构造 `RestClient` 或 `WebClient`。这里的 HTTP 客户端是 Spring HTTP Interface，不是 OpenFeign。

## 核心功能

- `BasicApiClient` 声明 `@HttpExchange`，不绑定具体主机，方法路径使用相对地址：
  - `getDictDataById(String id, Set<YesNoEnum> allEnabled)`：`GET basic/dict-type/by-id/{id}/dict-data`。
  - `getDictDataByCode(String code, Set<YesNoEnum> allEnabled)`：`GET basic/dict-type/by-code/{code}/dict-data`。
- 两个方法都通过 `@PathVariable` 绑定路径参数，`allEnabled` 通过 `@RequestParam(name = "allEnabled", required = false)` 声明为可选查询参数，类型为 `Set<YesNoEnum>`。
- 自动配置以 `HttpServicesConsts.GROUP_BASIC`（值为 `basic`）分组注册 `BasicApiClient`，只记录 trace 日志，不创建其他业务 Bean。
- 仓库 Nacos 公共配置将 `spring.http.serviceclient.basic.base-url` 指向 `lb://service-system`；使用 `lb://` 时需要调用方具备服务发现与 Spring Cloud LoadBalancer。
- 依赖 `toolkit-http-service`：在 Servlet Web 应用中，其自动配置会为所有 HTTP Service 分组追加 `HeaderAppendClientHttpRequestInterceptor`，写入 Sa-Token 服务间令牌与 `X-Login-Id` 请求头。
- 当前 `feature-basic-web` 的两个对应端点并未声明 `allEnabled` 查询参数，客户端传入的 `allEnabled` 不会被服务端用于过滤；接口返回值以服务端实现为准。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `api.BasicApiClient` | 基础功能 HTTP 接口声明，按字典类型主键/编码查询字典数据 |
| `autoconfigure.ApiBasicFeatureAutoConfiguration` | 将 `BasicApiClient` 注册到 `basic` 分组的自动配置 |
| `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 注册上述自动配置 |
| [`HttpServicesConsts`](../feature-core/src/main/java/tutorials4j/feature/core/consts/HttpServicesConsts.java) | 分组常量来源，`GROUP_BASIC = "basic"` |
| `DictDataVO`（来自 `feature-basic-entity`） | 两个接口方法的返回元素类型 |
| [`HeaderAppendClientHttpRequestInterceptor`](../../toolkit/toolkit-http-service/src/main/java/tutorials4j/toolkit/http/service/support/HeaderAppendClientHttpRequestInterceptor.java) | 为出站请求追加服务令牌和登录账号请求头 |
| [`ServiceHttpToolkitAutoConfiguration`](../../toolkit/toolkit-http-service/src/main/java/tutorials4j/toolkit/http/service/autoconfigure/ServiceHttpToolkitAutoConfiguration.java) | Servlet Web 应用中注册上述请求拦截器 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ApiBasicFeatureAutoConfiguration` | 模块在 classpath 且 `AutoConfiguration.imports` 被 Spring Boot 加载；类上没有 `@ConditionalOn*` | 以 `@ImportHttpServices(group = "basic", types = BasicApiClient.class)` 注册 HTTP Service 客户端代理；初始化后输出 trace 日志 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册：

```text
tutorials4j.feature.basic.autoconfigure.ApiBasicFeatureAutoConfiguration
```

### 覆盖与关闭

本模块没有配置开关、`@ConditionalOnProperty` 或 `@ConditionalOnMissingBean`。如需停用，可通过 `spring.autoconfigure.exclude` 排除 `ApiBasicFeatureAutoConfiguration`，或移除依赖；停用后需自行注册等效客户端。目标服务地址由 `spring.http.serviceclient.basic.base-url` 控制，修改该配置即可切换服务，无需改动接口或自动配置。分组名来自 `HttpServicesConsts.GROUP_BASIC`，固定为 `basic`。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。运行时使用 Spring Boot HTTP Service Client 的分组配置与 `toolkit-http-service` 的拦截器：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.http.serviceclient.basic.base-url` | `String` | 无（模块未提供默认值） | `basic` 分组的基础地址；仓库配置为 `lb://service-system` |
| `spring.http.serviceclient.basic.*` | 多种 | 由 Spring Boot 定义 | 同一分组的连接、超时等其他 HTTP 客户端配置由 Spring Boot 处理 |
| 无自有配置项 | - | - | 本模块没有 `@ConfigurationProperties`、`@Value` 或开关 |

`spring.http.serviceclient.basic.*` 的具体可用键与默认值取决于实际 Spring Boot 版本，升级时以对应版本文档和实际绑定结果为准；`toolkit-http-service` 的请求头追加只在 Servlet Web 应用中生效。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-basic-api</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
spring:
  http:
    serviceclient:
      basic:
        base-url: lb://service-system
```

上述配置与本工程 `docs/nacos/base.yaml` 一致。使用 `lb://service-system` 需要 Nacos 服务发现与 Spring Cloud LoadBalancer；若目标为固定地址，可改为 `http://host:port`。在业务 Bean 中注入后调用：

```java
private final BasicApiClient basicApiClient;

List<DictDataVO> data = basicApiClient.getDictDataByCode("xingzqy", null);
```

## 依赖关系

```text
feature-basic-entity ─────┐
toolkit-http-service ─────┴─ feature-basic-api ─ service-test
```

`feature-basic-api` 依赖 `toolkit-http-service`（HTTP Service 分组与请求头拦截器封装）和 `feature-basic-entity`（`DictDataVO`）；本工程 `service-test` 引入并注入 `BasicApiClient`。服务端对应实现为 `feature-basic-web` 的 `DictTypeBasicController`，两个模块互不依赖，避免循环依赖。

## 注意事项与扩展

- 接口路径必须与服务端保持一致：`/basic/dict-type/by-id/{id}/dict-data` 与 `/basic/dict-type/by-code/{code}/dict-data`；修改任一侧路径或参数时需同步另一侧。
- 客户端声明了可选 `allEnabled`，但当前服务端端点没有该参数，调用时即使传入也不会影响结果；如需按启用状态过滤，需要服务端先实现对应参数或新端点。
- 按编码查询时，服务端字典类型编码不存在会抛出 `FIND_ENTITY_NOT_EXISTS` 并返回 422；客户端需要由宿主处理非 2xx 响应，模块本身不做降级或重试。
- `base-url` 未配置时客户端目标地址无法确定；自动配置没有额外校验，需在宿主保证配置存在。
- 超时、重试、负载均衡、认证等由宿主 HTTP 客户端、服务发现与 LoadBalancer 配置决定，本模块不提供默认策略。
- 请求头拦截器依赖 Sa-Token 的 `SaSameUtil` 与当前登录上下文；无认证基础设施或非 Servlet 应用时，请求头可能为空，需确认服务端鉴权策略或自行配置等效拦截器。
- 扩展远程契约时，可在 `BasicApiClient` 增加方法，但必须同时确认服务端已有对应 Controller 路径与参数。

## 相关文档

- [015-web模块-基于Spring Boot的HTTP客户端日志与默认配置实战](../../docs/blog/015.md)
