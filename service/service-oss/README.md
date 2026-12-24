# 对象存储微服务

> 对象存储能力可执行服务（artifactId: `service-oss`），默认端口 9807，装配 feature-oss-web 并通过 x-file-storage 提供文件上传、查询与下载。

## 模块简介

`service-oss` 是本工程的对象存储微服务。它自身只有启动类与 JPA 扫描配置，业务实现来自 [feature-oss-web](../../feature/feature-oss-web/README.md)、[feature-oss-service](../../feature/feature-oss-service/README.md) 与 [feature-oss-entity](../../feature/feature-oss-entity/README.md)，存储适配由 `toolkit-oss` 引入的 x-file-storage 提供。

服务把文件元数据保存到 `oss_file_detail`、分片信息保存到 `oss_file_part_detail`，文件内容则写入配置的存储平台。仓库示例配置启用了 local-plus 与 MinIO 两个平台，默认平台为 `minio-1`。

其他服务通过 [feature-oss-api](../../feature/feature-oss-api/README.md) 的 HTTP Interface 客户端，以 `lb://service-oss` 作为分组地址调用本服务；仓库网关示例路由中没有 `/api/oss/**`，如需外部经网关访问应补充路由。该模块适用于独立部署、集中管理文件元数据与对象存储平台访问的场景。

## 核心功能

- 暴露 `feature-oss-web` 提供的 REST 接口：`/oss/upload/single`、`/oss/download/{id}`、`/oss/query/{id}`、`/oss/query/{id}/part`、`/oss/query/page`。
- 通过 `DatabaseFileRecorder` 把 `FileInfo` / `FilePartInfo` 持久化为文件详情与分片实体，并回填雪花主键。
- 通过 `toolkit-oss` 的 `OssComponent` 与 `FileStorageService` 完成上传、缩略图生成、下载和响应头构造。
- 当前工程引入 `x-file-storage-spring` 与 MinIO SDK，仓库示例配置同时提供 `local-plus-1` 与 `minio-1` 平台，默认平台为 `minio-1`。
- `OssServiceConfiguration` 扫描 `tutorials4j.feature.oss.entity` 与 `tutorials4j.feature.oss.repository`，仓库基类为 `QueryRepositoryImpl`。
- 通过资源服务启动器获得 Spring MVC、Sa-Token、Caffeine/Redis 缓存、Actuator、Prometheus、Brave 追踪与 Nacos 能力。
- 通过 Nacos 导入 MySQL、JPA、Redis、缓存等公共配置；`mq.yaml` 与 `security.yaml` 在 `application.yml` 中被注释，当前未导入。
- 服务启用优雅关闭并注册到 Nacos。
- 启动时由 `SpringBootApplication` 扫描 `tutorials4j.service.oss`，没有自有业务控制器或服务。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`OssServiceApplication`](src/main/java/tutorials4j/service/oss/OssServiceApplication.java) | 启动类，`@SpringBootApplication` |
| [`OssServiceConfiguration`](src/main/java/tutorials4j/service/oss/config/OssServiceConfiguration.java) | 扫描 OSS 实体与仓库，仓库基类为 `QueryRepositoryImpl` |
| [`application.yml`](src/main/resources/application.yml) | 端口、应用名、Nacos 配置导入与服务发现配置 |
| [`pom.xml`](pom.xml) | 依赖 `feature-oss-web` 与资源服务启动器 |
| [`OssUploadController`](../../feature/feature-oss-web/src/main/java/tutorials4j/feature/oss/controller/OssUploadController.java) | 上传接口实现 |
| [`OssDownloadController`](../../feature/feature-oss-web/src/main/java/tutorials4j/feature/oss/controller/OssDownloadController.java) | 下载/预览接口实现 |
| [`OssQueryController`](../../feature/feature-oss-web/src/main/java/tutorials4j/feature/oss/controller/OssQueryController.java) | 详情、分片与分页查询接口实现 |
| [`DatabaseFileRecorder`](../../feature/feature-oss-service/src/main/java/tutorials4j/feature/oss/component/DatabaseFileRecorder.java) | x-file-storage 数据库记录器 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 本模块自有：无 | - | 本模块没有 `@AutoConfiguration` 类，启动类扫描 `tutorials4j.service.oss` |
| `WebOssFeatureAutoConfiguration` | 依赖 `feature-oss-web` 且自动配置加载 | 扫描并注册 OSS 控制器 |
| `ServiceOssFeatureAutoConfiguration` | 依赖 `feature-oss-service` 且自动配置加载 | 扫描服务与 `DatabaseFileRecorder` |
| `OssToolkitAutoConfiguration` | 依赖 `toolkit-oss` 且自动配置加载 | `@EnableFileStorage`，绑定 `OssProperties`，注册日志切面与 `OssComponent` |
| `MetricsOssToolkitAutoConfiguration` | 存在 `MeterRegistry` 且 `tutorials4j.toolkit.oss.metrics.enabled` 为真（缺失时按真处理） | 注册文件存储指标收集器与指标切面 |
| `WebmvcSaTokenSecurityToolkitAutoConfiguration` | classpath 存在 `SaServletFilter` 且为 Servlet Web 应用 | 注册 Sa-Token Servlet 过滤器、安全上下文过滤器与拦截器 |

### 自动配置注册

- 本模块没有自有的 `AutoConfiguration.imports`；启动类通过 `@SpringBootApplication` 扫描 `tutorials4j.service.oss`。
- `feature-oss-web`、`feature-oss-service`、`toolkit-oss` 的自动配置由各自依赖的 `AutoConfiguration.imports` 注册。
- `OssServiceConfiguration` 是普通配置类，负责实体与仓库扫描；不使用它时文件元数据无法持久化。

### 覆盖与关闭

- 本模块没有自有开关或 `@ConditionalOnProperty`；可通过 `spring.autoconfigure.exclude` 排除依赖模块的自动配置。
- `OssToolkitAutoConfiguration` 会启用 `FileStorageService`；若不希望启用对象存储，需移除依赖或排除该自动配置。
- 指标切面可通过 `tutorials4j.toolkit.oss.metrics.enabled=false` 关闭；但仓库示例 [docs/nacos/service-oss.yaml](../../docs/nacos/service-oss.yaml) 使用的是 `tutorials4j.oss.metrics`，与实际属性前缀不一致。
- 安全策略由 Nacos 控制。当前 `application.yml` 未导入 `security.yaml`，Sa-Token 过滤器若没有其他策略配置，`auth-strategies` 与 `before-auth-strategies` 将保持默认空列表。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项。`application.yml`、Nacos 示例配置与第三方配置的关键项如下：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9807` | HTTP 监听端口 |
| `server.shutdown` | string | `graceful` | 优雅关闭 |
| `spring.application.name` | string | `service-oss` | 应用名与服务注册名 |
| `spring.config.import` | 列表 | 见源码 | 导入 Nacos 公共配置（environment、base、management、logger、datasource、jpa、redis、cache）与 `service-oss.yaml`；`mq.yaml`、`security.yaml` 被注释 |
| `spring.cloud.nacos.discovery.server-addr` | string | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` | Nacos 地址 |
| `spring.cloud.nacos.discovery.namespace` | string | `${TUTORIALS4J_NACOS_NAMESPACE:public}` | Nacos 命名空间 |
| `spring.cloud.nacos.discovery.group` | string | `DEFAULT_GROUP` | 服务发现分组 |
| `spring.cloud.nacos.discovery.username` / `password` | string | `nacos` / `nacos` | Nacos 认证信息，可由环境变量覆盖 |
| `spring.datasource.*` / `spring.jpa.*` | - | 由 Nacos 提供 | MySQL 数据源与 JPA 配置，第三方提供 |
| `spring.data.redis.*` | - | 由 Nacos 提供 | Redis 连接，供 Sa-Token 与缓存使用 |
| `dromara.x-file-storage.default-platform` | string | 示例为 `minio-1` | 默认存储平台，由 x-file-storage 提供 |
| `dromara.x-file-storage.minio[]` / `local-plus[]` | 列表 | 示例提供 `minio-1`、`local-plus-1` | 存储平台配置；示例中的访问密钥、桶名、endpoint 需按环境替换 |
| `tutorials4j.toolkit.oss.metrics.*` | - | 示例文件使用 `tutorials4j.oss.metrics.*` | 实际绑定前缀为 `tutorials4j.toolkit.oss`，示例键需修正后才能生效 |

## 快速开始

### 启动方式与最简配置

启动类：`tutorials4j.service.oss.OssServiceApplication`。本模块未定义 Profile，配置通过 `application.yml` 与 Nacos 导入。

```yaml
server:
  port: 9807
  shutdown: graceful
spring:
  application:
    name: service-oss
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
```

完整配置见 [application.yml](src/main/resources/application.yml)。启动前需要 Nacos（提供数据源、JPA、Redis、缓存等公共配置）、MySQL、Redis，以及按 `dromara.x-file-storage` 配置可用的存储平台（仓库示例为 MinIO，桶名 `tutorials4j`、endpoint `http://localhost:9000/`）。构建后可执行：

```bash
mvn -pl service/service-oss -am spring-boot:run
```

## 依赖关系

- 工程内依赖：`feature-oss-web`、`assembly-resource-service-starter`。
- 分层链路：`service-oss` → `feature-oss-web` → `feature-oss-service` → `feature-oss-entity`；`toolkit-oss` 随 `feature-oss-web` 引入，提供 x-file-storage Spring 集成、MinIO SDK、`OssComponent` 与指标切面。
- 调用契约：其他服务可使用 `feature-oss-api` 的 `OssApiClient`，通过仓库公共配置中的 `spring.http.serviceclient.oss.base-url=lb://service-oss` 访问。
- 网关示例未配置 `/api/oss/**` 路由；若需要对公网或前端暴露，应新增路由并核对 `StripPrefix`。
- 当前模块未引入 Spring Cloud Bus 启动器，不依赖 RabbitMQ。

## 注意事项与扩展

- 当前 `application.yml` 中 `mq.yaml`、`security.yaml` 均被注释；若需要消息总线或服务间鉴权，应恢复导入或通过部署配置补齐。
- 仓库示例中的 `tutorials4j.oss.metrics.*` 与实际 `tutorials4j.toolkit.oss` 前缀不一致，按示例配置无法绑定到 `OssProperties`；部署前需确认使用正确前缀。
- 当前适配依赖为 `x-file-storage-spring` 与 MinIO，仓库示例中的阿里云 OSS、腾讯云 COS、七牛、S3 等注释配置没有对应的平台 SDK 依赖；启用前需引入相应适配模块。
- 分页接口的筛选条件当前不会生效（`FileDetailQuery.addSpec()` 为空），这会影响所有依赖 `/oss/query/page` 的调用方。
- 文件下载通过 `OssComponent.download` 读取完整字节数组，大文件会占用堆内存；需要流式下载时需扩展 `OssComponent` 或新增端点。
- 数据库表结构由 JPA 配置管理，仓库示例的 `ddl-auto` 为 `update`；生产环境应使用明确的迁移方案。
- 示例路由中未包含 `service-oss` 的网关入口，但其他服务仍可通过 `lb://service-oss` 直接调用，实际暴露策略需按部署确认。

## 相关文档

- [086-对象存储模块-基于 Spring Boot 的文件存储模块监控设计与实现](../../docs/blog/086.md)
- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
