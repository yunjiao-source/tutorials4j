# 对象存储接口模块

> 对象存储功能的 HTTP 接口契约层（artifactId: `feature-oss-api`），通过 Spring HTTP Interface 声明上传、下载与查询能力。

## 模块简介

本模块是 `feature-oss-*` 四层结构（api / entity / service / web）中的接口层。它不实现控制器，也不包含文件存储业务逻辑，只提供 `OssApiClient` 接口声明与自动配置类，将接口注册为 Spring HTTP Service 客户端。

实际端点由同工程的 [feature-oss-web](../feature-oss-web/README.md) 提供、由 [service-oss](../../service/service-oss/README.md) 运行；本模块供其他可执行服务（例如 [service-test](../../service/service-test/README.md)）以依赖方式注入客户端，借助服务发现与负载均衡远程调用对象存储能力，无需直接依赖控制器实现。

适用于把文件上传、查询、下载作为服务间能力复用的场景，尤其适合 Web 实现与调用方分离的微服务部署。接口层本身不包含认证逻辑，服务间令牌与登录账号请求头由 `toolkit-http-service` 统一追加，是否校验取决于调用链路上的安全配置。

## 核心功能

- 定义 `OssApiClient` 接口并标注 `@HttpExchange`，集中声明对象存储的远程调用契约。
- 下载/预览：`GET oss/download/{id}`，`preview` 默认为 `false`，返回 `ResponseEntity<?>`。
- 查询文件：`GET oss/query/{id}` 返回 `FileInfo`；`GET oss/query/{id}/part` 返回 `List<FilePartInfo>`。
- 上传：`POST oss/upload/single`，接收 `MultipartFile` 与 `@ModelAttribute UploadParams`，返回 `FileInfo`。
- 自动配置以 `GROUP_OSS`（值为 `oss`）注册 HTTP Service 分组，组内客户端类型为 `OssApiClient`。
- 分组地址由 Spring Framework 的服务客户端配置提供，仓库示例使用 `lb://service-oss`，需要调用方具备服务发现与负载均衡能力。
- 依赖 `toolkit-http-service`；在 Servlet Web 应用中，工具包会为所有 HTTP Service 分组追加 Same-Token 与 `X-Login-Id` 请求头。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`OssApiClient`](src/main/java/tutorials4j/feature/oss/api/OssApiClient.java) | 对象存储 HTTP 接口声明，包含下载、详情、分片查询与单文件上传四个方法 |
| [`ApiOssFeatureAutoConfiguration`](src/main/java/tutorials4j/feature/oss/autoconfigure/ApiOssFeatureAutoConfiguration.java) | 自动配置类，通过 `@ImportHttpServices` 把 `OssApiClient` 注册到 `oss` 分组 |
| [`AutoConfiguration.imports`](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports) | Spring Boot 自动配置注册文件 |
| [`HttpServicesConsts`](../feature-core/src/main/java/tutorials4j/feature/core/consts/HttpServicesConsts.java) | 分组常量来源，`GROUP_OSS = "oss"` |
| [`UploadParams`](../../toolkit/toolkit-core/src/main/java/tutorials4j/toolkit/core/model/UploadParams.java) | 上传参数模型，包含平台、业务对象、保存文件名与缩略图尺寸 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ApiOssFeatureAutoConfiguration` | 自动配置本身无显式条件注解 | 以 `@ImportHttpServices(group = "oss", types = OssApiClient.class)` 注册 `OssApiClient` 的 HTTP Service 客户端代理；加载时输出 trace 日志 |

### 自动配置注册

- 通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册 `tutorials4j.feature.oss.autoconfigure.ApiOssFeatureAutoConfiguration`。
- 不需要调用方在启动类上添加扫描注解；只要依赖本模块，Spring Boot 就会加载该自动配置。
- 客户端分组地址属于 Spring Framework 配置，不属于本模块的 `@ConfigurationProperties`；仓库示例配置见 [docs/nacos/base.yaml](../../docs/nacos/base.yaml)。

### 覆盖与关闭

- 本模块没有自有开关、`@ConditionalOnProperty` 或 `@ConditionalOnMissingBean`；如需停用，可通过 `spring.autoconfigure.exclude` 排除 `ApiOssFeatureAutoConfiguration`。
- `spring.http.serviceclient.oss.base-url` 必须指向可用的对象存储服务地址；使用 `lb://` 时调用方需引入服务发现与 Spring Cloud LoadBalancer。
- 请求头追加由 `toolkit-http-service` 的 `ServiceHttpToolkitAutoConfiguration` 完成，该自动配置仅在 Servlet Web 应用中生效；响应式调用方需自行配置等效的请求拦截器。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项。影响本模块行为的配置由 Spring Framework 解析：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.http.serviceclient.oss.base-url` | URL 字符串 | 无 | `oss` 分组的基础地址；仓库示例为 `lb://service-oss` |
| `spring.http.serviceclient.oss.*` | - | - | HTTP Service 分组其他属性由 Spring Framework 按实际版本提供，本模块不额外定义 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.feature</groupId>
    <artifactId>feature-oss-api</artifactId>
    <version>${revision}</version>
</dependency>
```

### 前置配置与使用

调用方的配置示例（取自仓库公共 Nacos 配置的 `oss` 分组）：

```yaml
spring:
  http:
    serviceclient:
      oss:
        base-url: lb://service-oss
```

在业务 Bean 中直接注入接口即可：

```java
private final OssApiClient ossApiClient;

FileInfo info = ossApiClient.upload(file, UploadParams.builder().isImageType(true).build());
```

## 依赖关系

- 本模块依赖 `toolkit-http-service`（HTTP Service 分组与请求头拦截器封装）、`feature-oss-entity`（跨层共享的实体依赖，本模块源码未直接引用实体）和 `x-file-storage-core`（`FileInfo`、`FilePartInfo` 等模型）。
- 分层关系为 `feature-oss-api` 独立定义契约；`feature-oss-web` 依赖 `feature-oss-service`、`feature-oss-service` 依赖 `feature-oss-entity`，由 Web 层实现接口路径。
- 下游消费者为 `service-test` 等需要远程调用对象存储的服务；服务端实现为 `service-oss`。

## 注意事项与扩展

- 接口路径必须与服务端控制器保持一致：上传 `/oss/upload/single`、查询 `/oss/query/{id}` 与 `/oss/query/{id}/part`、下载 `/oss/download/{id}`；修改任一侧签名时需要同步调整另一侧。
- `OssApiClient.upload` 的 `params` 使用 `@ModelAttribute` 绑定，服务端 `OssUploadController` 同样使用 `@ModelAttribute UploadParams`；不要假设 `UploadParams.Builder` 的默认缩略图尺寸会自动生效。
- `preview` 默认为 `false`，即默认按附件下载。
- 该模块只声明契约，不实现超时、重试、降级或文件类型校验；相关策略由调用方 HTTP 客户端配置决定。
- 服务间请求头是否被目标服务校验，取决于目标服务的安全配置；本仓库示例中 `service-oss` 未导入 `security.yaml`，部署前应确认鉴权策略。

## 相关文档

- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
