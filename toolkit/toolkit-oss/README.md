# 对象存储工具包

> 基于 x-file-storage 提供统一上传、下载、随机目录与监控切面的对象存储工具包（`toolkit-oss`）。

## 模块简介

本模块本身不实现任何厂商 SDK 适配，而是通过 `x-file-storage-spring` 的 `@EnableFileStorage` 激活多平台文件存储能力，并在其之上补充三类工程化能力：上传/下载组件 `OssComponent`、覆盖文件存储调用的日志切面与 Micrometer 指标切面、以及随机目录生成策略。厂商平台（本地、MinIO、阿里云 OSS、腾讯云 COS 等）的接入配置由 x-file-storage 的标准配置完成，本模块不另外定义厂商配置类。

模块位于 `toolkit` 聚合下，依赖 `toolkit-core`、`x-file-storage-spring` 与 `minio`，Micrometer 为 optional 依赖。自动配置会注册 `OssComponent`、`LoggingFileStorageAspect`；当容器存在 `MeterRegistry` 且未关闭指标开关时，再注册指标收集器与指标切面。

适用场景：需要统一封装上传/下载能力的微服务；需要随机对象路径、图片缩略图、按业务对象归档；需要通过 Prometheus 观察上传/下载成功率、耗时、文件大小与活跃任务数的工程。

## 核心功能

- `@EnableFileStorage` 启用 x-file-storage，自动装配 `FileStorageService`。
- `OssComponent.upload` 构建上传请求：随机目录、平台、业务对象 ID/类型、保存文件名、进度监听、图片缩略图。
- `OssComponent.download` 支持预览（`inline`）与下载（`attachment`），并设置 UTF-8 媒体类型与文件名。
- 上传参数 `UploadParams` 使用 `NOOP` 表示空参数；`isImageType=true` 时默认缩略图尺寸为 200×150，可在 `OssComponent` 中传入实际宽高。
- `LoggingFileStorageAspect` 覆盖上传、分片上传、下载、删除、复制、移动、签名 URL、ACL、元数据等操作，在 DEBUG 级别输出前后日志。
- `MetricsFileStorageAspect` 采集上传、分片上传各阶段、删除、下载的成功/失败次数、耗时、文件大小与活跃任务数。
- `FileStorageMetricsCollector` 生成 `file.storage.<operation>.*` 指标，并支持全局标签与分位数配置。
- `RandomFolderOptions` 从 UUID 中截取字符生成随机子目录。
- `OssErrorCode.FILE_UPLOAD_OSS_FAIL` 在上传返回 `null` 时抛出统一业务异常。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.oss.autoconfigure.OssProperties` | 绑定随机目录与指标配置 |
| `...autoconfigure.RandomFolderOptions` | 多级随机目录生成 |
| `...autoconfigure.OssToolkitAutoConfiguration` | 启用文件存储，注册日志切面与 `OssComponent` |
| `...autoconfigure.MetricsOssToolkitAutoConfiguration` | 指标收集器与指标切面的条件装配 |
| `...component.OssComponent` | 上传、下载与缩略图封装 |
| `...component.LoggingFileStorageAspect` | 文件存储操作日志切面 |
| `...component.SimpleProgressListener` | 上传/下载进度日志监听器 |
| `...metrics.FileStorageMetricsCollector` | Micrometer 指标收集 |
| `...metrics.MetricsFileStorageAspect` | 指标采集切面 |
| `OssErrorCode` | 上传失败错误码 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `OssToolkitAutoConfiguration` | 无显式条件（类路径存在 x-file-storage 由强依赖保证） | `@EnableFileStorage`、`LoggingFileStorageAspect`、`OssComponent(fileStorageService, properties)` |
| `MetricsOssToolkitAutoConfiguration` | `@ConditionalOnBean(MeterRegistry.class)` 且 `tutorials4j.toolkit.oss.metrics.enabled=true`（缺失时匹配） | `FileStorageMetricsCollector`、`MetricsFileStorageAspect`，二者均带 `@ConditionalOnMissingBean` |

### 自动配置注册

`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 依次注册两个类：`OssToolkitAutoConfiguration`、`MetricsOssToolkitAutoConfiguration`。文件存储平台自身的配置由 x-file-storage 的自动配置处理。

### 覆盖与关闭

- 指标能力有两个开关条件：容器中必须存在 `MeterRegistry`，且 `tutorials4j.toolkit.oss.metrics.enabled` 不为 `false`（`matchIfMissing=true`）。
- `FileStorageMetricsCollector` 与 `MetricsFileStorageAspect` 可用自定义同类型 Bean 覆盖（`@ConditionalOnMissingBean`）。
- `OssComponent` 与 `LoggingFileStorageAspect` 没有 `@ConditionalOnMissingBean`，不能通过声明同类型 Bean 覆盖；需排除 `OssToolkitAutoConfiguration` 后自行装配。
- 存储平台选择由 x-file-storage 的 `default-platform` 与各平台配置决定，本模块没有平台切换开关。
- 可通过 `spring.autoconfigure.exclude` 排除本模块自动配置类。

## 配置项

本模块自有前缀：`tutorials4j.toolkit.oss`（`OssProperties`）。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `random-folder.chars-per-sub-dir` | `int` | `2` | 每级子目录字符数 |
| `random-folder.total-sub-dirs` | `int` | `1` | 生成子目录级数 |
| `metrics.enabled` | `boolean` | `true` | 指标自动配置开关 |
| `metrics.tags` | `List<String>` | 空列表 | 附加全局标签，格式为 `key=value` |
| `metrics.percentiles` | `double[]` | `0.5,0.95,0.99` | 文件大小与耗时指标的分位数 |

### 外部组件配置（x-file-storage）

以下配置不属于 `OssProperties`，由 x-file-storage 绑定；仓库示例见 [service-oss.yaml](../../docs/nacos/service-oss.yaml)。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `dromara.x-file-storage.default-platform` | `String` | 无 | 默认存储平台标识 |
| `dromara.x-file-storage.thumbnail-suffix` | `String` | 无 | 缩略图后缀 |
| `dromara.x-file-storage.<platform>[]` | `List` | 无 | 平台配置数组，每个元素包含 `platform`、`enable-storage`、`domain`、`base-path`、`access-key`、`secret-key`、`end-point`、`bucket-name` 等字段 |

仓库配置中出现的平台键包括 `local-plus`、`minio`，以及注释形式的 `huawei-obs`、`aliyun-oss`、`qiniu-kodo`、`tencent-cos`、`baidu-bos`、`upyun-uss`、`amazon-s3`、`webdav`；各平台支持的字段由 x-file-storage 定义。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-oss</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
tutorials4j:
  toolkit:
    oss:
      random-folder:
        chars-per-sub-dir: 2
        total-sub-dirs: 1
      metrics:
        enabled: true
        tags:
          - application=service-demo
        percentiles: 0.5,0.95,0.99

dromara:
  x-file-storage:
    default-platform: minio-1
    thumbnail-suffix: ".min.jpg"
    minio:
      - platform: minio-1
        enable-storage: true
        access-key: minio
        secret-key: minio-secret
        end-point: http://localhost:9000/
        bucket-name: tutorials4j
        base-path: test/
        domain: ""
```

## 依赖关系

| 依赖 | 作用 |
| --- | --- |
| `toolkit-core` | 配置前缀、`UploadParams`、`MetricsOptions`、统一错误码 |
| `org.dromara.x-file-storage:x-file-storage-spring` | 文件存储抽象、Spring 集成与平台适配 |
| `io.minio:minio` | MinIO 平台 SDK |
| `io.micrometer:micrometer-core`（optional） | 指标收集与切面 |

## 注意事项与扩展

- 本模块没有多厂商 `@ConfigurationProperties`，厂商配置统一由 x-file-storage 负责；请勿把 `dromara.x-file-storage.*` 当作本模块配置项。
- 仓库 `docs/nacos/service-oss.yaml` 中指标前缀写为 `tutorials4j.oss`，与当前源码的 `tutorials4j.toolkit.oss` 不一致；按源码应使用 `tutorials4j.toolkit.oss`。
- `RandomFolderOptions.randomPath` 按 `charsPerSubDir × totalSubDirs` 从 32 位 UUID 中截取，未做范围校验；配置过大时会发生下标越界。
- `OssComponent.upload` 仅在 DEBUG 日志开启时注册进度监听器，而 `SimpleProgressListener` 本身按 INFO 输出进度，可能产生较多日志。
- 下载通过 `bytes()` 一次性读入内存，大文件场景需评估内存占用，或直接使用 `FileStorageService` 的流式接口。
- `UploadParams` 的 `platform`、`objectId`、`objectType`、`saveFilename` 为空时不会写入对应字段，由 x-file-storage 使用默认值。
- 指标切面目前为 upload、initiateMultipartUpload、uploadPart、completeMultipartUpload、abortMultipartUpload、delete、download 采集指标；收集器中的 `recordListFilesCount`、`recordListPartsCount` 尚无切面调用。
- 指标标签由 `platform`、可选 `extension`、`operation`、`error` 以及 `metrics.tags` 组成；`metrics.enabled` 仅作用于自动配置条件，收集器本身不再次判断该值。
- 上传返回 `null` 会抛出 `OssErrorCode.FILE_UPLOAD_OSS_FAIL`；参数为空由 `Assert.notNull` 抛出 `IllegalArgumentException`。

## 相关文档

- [086-对象存储模块-基于Spring Boot的文件存储模块监控设计与实现](../../docs/blog/086.md)
- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
