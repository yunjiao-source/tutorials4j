# 对象存储 Web 模块

> 对象存储的 REST 控制器层（artifactId: `feature-oss-web`），提供 `/oss/upload`、`/oss/query`、`/oss/download` 接口。

## 模块简介

本模块是 `feature-oss-*` 四层结构中的 Web 层，依赖 `feature-oss-service` 与 `toolkit-oss`，通过三个控制器暴露单文件上传、文件详情查询、分片查询、分页查询以及下载/预览能力。

上传与下载委托 `toolkit-oss` 的 `OssComponent` 完成，文件元数据读写由 `feature-oss-service` 的 `FileDetailService` 和 Repository 完成。模块不包含应用启动类、JPA 扫描配置或安全配置，实际由 [service-oss](../../service/service-oss/README.md) 加载并运行。

适用于在微服务中独立部署对象存储服务的场景：调用方可使用 [feature-oss-api](../feature-oss-api/README.md) 通过 HTTP Interface 远程访问，也可由网关暴露 REST 接口；Web 层本身只负责参数绑定、调用与 HTTP 响应封装。

## 核心功能

- 上传：`OssUploadController` 提供 `POST /oss/upload/single`，接收 `MultipartFile` 与 `@ModelAttribute UploadParams`，调用 `OssComponent.upload(file, params)` 并返回 `FileInfo`。
- 下载/预览：`OssDownloadController` 提供 `GET /oss/download/{id}`，`preview` 默认为 `false`；通过 `FileDetailService.fetchById` 读取文件记录，转换为 `FileInfo` 后调用 `OssComponent.download`。
- 文件详情：`OssQueryController` 提供 `GET /oss/query/{id}`，读取数据库记录并转换为 `FileInfo`，不访问存储平台。
- 分片查询：`GET /oss/query/{id}/part`，按文件记录的 `uploadId` 查询分片记录并转换为 `FilePartInfo` 列表。
- 分页查询：`GET /oss/query/page`，接收 `FileDetailQuery` 与 `Pageable`，返回 `PagedModel<FileInfo>`；当前筛选条件不会生效。
- 下载响应头：文件内容类型取自记录的 MIME 类型并附加 UTF-8；`preview=true` 时使用 `inline`，默认使用 `attachment` 并携带 UTF-8 原始文件名。
- 接口均带有 Springdoc/OpenAPI 注解，说明参数、响应码与限制；文件记录不存在时按接口说明抛出 `ErrorCodeException`（HTTP 422）。
- 上传参数支持平台、业务对象 ID/类型、保存文件名、是否图片及缩略图宽高；上传路径由 `tutorials4j.toolkit.oss.random-folder` 配置生成。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`OssUploadController`](src/main/java/tutorials4j/feature/oss/controller/OssUploadController.java) | `/oss/upload` 控制器，提供单文件上传 |
| [`OssDownloadController`](src/main/java/tutorials4j/feature/oss/controller/OssDownloadController.java) | `/oss/download` 控制器，按 ID 下载或预览文件 |
| [`OssQueryController`](src/main/java/tutorials4j/feature/oss/controller/OssQueryController.java) | `/oss/query` 控制器，提供详情、分片与分页查询 |
| [`WebOssFeatureAutoConfiguration`](src/main/java/tutorials4j/feature/oss/autoconfigure/WebOssFeatureAutoConfiguration.java) | 自动配置类，扫描 controller 包 |
| [`FileDetailService`](../feature-oss-service/src/main/java/tutorials4j/feature/oss/service/FileDetailService.java) | 下载与查询控制器依赖的文件详情服务 |
| [`FileStorageSpringEntityConvert`](../feature-oss-service/src/main/java/tutorials4j/feature/oss/util/FileStorageSpringEntityConvert.java) | 将实体转换为 `FileInfo` 供下载与返回 |
| `OssComponent`（toolkit-oss） | 执行 x-file-storage 上传、下载并构造 HTTP 响应 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `WebOssFeatureAutoConfiguration` | 自动配置本身无显式条件注解 | 扫描 `tutorials4j.feature.oss.controller`，注册三个控制器；加载时输出 trace 日志 |

### 自动配置注册

- 通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册 `tutorials4j.feature.oss.autoconfigure.WebOssFeatureAutoConfiguration`。
- 控制器所需的 `FileDetailService`、Repository、`FilePartDetailRepository` 由 [feature-oss-service](../feature-oss-service/README.md) 自动配置与应用层 JPA 扫描共同提供；`OssComponent` 由 `toolkit-oss` 自动配置提供。
- 使用方必须接入 `feature-oss-service`、配置实体与 Repository 扫描，并提供 `FileStorageService` 的存储平台配置，否则控制器无法完成启动装配或运行。

### 覆盖与关闭

- 本模块没有配置开关或 `@ConditionalOnProperty`；可通过 `spring.autoconfigure.exclude` 排除 `WebOssFeatureAutoConfiguration`。
- 没有局部过滤器、权限注解或请求校验器；接口鉴权依赖部署侧的安全配置。
- 上传大小、超时等由 Servlet/Spring Boot 或网关配置决定，本模块未声明。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项。以下配置由依赖模块或第三方提供，但会影响本模块行为：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.oss.random-folder.chars-per-sub-dir` | int | `2` | 每级随机子目录的字符数，由 `toolkit-oss` 的 `OssProperties` 绑定 |
| `tutorials4j.toolkit.oss.random-folder.total-sub-dirs` | int | `1` | 随机子目录级数，上传时传入 `randomPath("/")` |
| `tutorials4j.toolkit.oss.metrics.enabled` | boolean | `true` | `toolkit-oss` 指标切面开关，装配条件为存在 `MeterRegistry` 且属性为 `true`（缺失时按 `true` 处理） |
| `tutorials4j.toolkit.oss.metrics.tags` | 字符串列表 | 空 | 附加到 OSS 指标的全局标签 |
| `tutorials4j.toolkit.oss.metrics.percentiles` | 小数数组 | `0.5, 0.95, 0.99` | 指标百分位配置 |
| `dromara.x-file-storage.*` | - | 无 | x-file-storage 的平台配置，由使用方在部署配置中提供 |

> 仓库示例 [docs/nacos/service-oss.yaml](../../docs/nacos/service-oss.yaml) 使用了 `tutorials4j.oss.metrics.*`，而当前 `OssProperties` 的前缀是 `tutorials4j.toolkit.oss`；示例中的 `tutorials4j.oss` 键不会绑定到 `OssProperties`，部署前需确认实际配置前缀。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.feature</groupId>
    <artifactId>feature-oss-web</artifactId>
    <version>${revision}</version>
</dependency>
```

### 运行前提

本模块不能独立启动，需挂载到可执行的 Servlet Web 服务。直接使用本仓库 [service-oss](../../service/service-oss/README.md) 即可获得：

- `feature-oss-service` 的实体扫描与 JPA 仓库；
- `toolkit-oss` 的 `FileStorageService` 与 MinIO 依赖；
- Nacos 中的 MySQL、Redis、对象存储平台配置。

接口路径汇总：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/oss/upload/single` | 单文件上传 |
| GET | `/oss/download/{id}` | 下载或预览，`preview` 默认 `false` |
| GET | `/oss/query/{id}` | 查询文件详情 |
| GET | `/oss/query/{id}/part` | 查询分片信息 |
| GET | `/oss/query/page` | 分页查询文件 |

## 依赖关系

- 本模块依赖 `feature-oss-service` 与 `toolkit-oss`。
- `toolkit-oss` 引入 `x-file-storage-spring` 与 MinIO SDK，因此当前工程直接提供 MinIO 与 local-plus 平台能力；如需其他厂商平台，需要额外引入对应的 x-file-storage 存储模块。
- 下游运行模块为 `service-oss`；接口契约由 `feature-oss-api` 定义，调用方通过 `lb://service-oss` 访问。
- `FileDetailEntity` 与两个 JPA 仓库由 `feature-oss-service`/`feature-oss-entity` 提供，Web 层不直接定义实体。

## 注意事项与扩展

- 分页接口的 `FileDetailQuery` 当前 `addSpec()` 为空，`filename`、`platform`、`objectId`、`objectType`、时间范围等筛选参数不会参与查询。
- 上传使用 `@ModelAttribute` 绑定 `UploadParams`，不会走 `UploadParams.Builder`；`isImageType=true` 时必须显式提供 `thWidth`/`thHeight`，否则不会自动获得 `200x150` 的默认缩略图尺寸。
- 下载通过 `OssComponent.download` 读取完整字节数组，响应内容为内存中的 `byte[]`；大文件场景需评估内存占用，或改用流式下载扩展。
- 文件记录不存在时按 `fetchById` 的异常处理返回 422；接口文档中已注明。
- 控制器未实现权限注解；网关或使用方的 Sa-Token 配置决定访问控制。仓库示例的 `service-oss` 未导入 `security.yaml`，需要确认默认鉴权策略。
- 当前接口没有暴露删除、更新文件能力，也没有批量上传；这些属于潜在扩展点，需要同时扩展服务层与持久化层。

## 相关文档

- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
- [086-对象存储模块-基于 Spring Boot 的文件存储模块监控设计与实现](../../docs/blog/086.md)
