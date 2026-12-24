# 对象存储服务模块

> 对象存储的业务与持久化层（artifactId: `feature-oss-service`），提供 JPA 仓库、服务、x-file-storage 记录器与模型转换。

## 模块简介

本模块位于 `feature-oss-*` 的 entity 与 web 之间，负责把 x-file-storage 的文件模型持久化到数据库，并对外提供文件详情、分页查询与分片记录的服务能力。

核心实现是 `DatabaseFileRecorder`：它实现 x-file-storage 的 `FileRecorder`，在文件保存、更新、按 URL 查询、删除、分片保存与分片清理时调用 JPA 仓库。`FileDetailService`、`FilePartDetailService` 则封装基础 CRUD 与分页查询。

模块本身不暴露 REST 接口，也不负责 Spring 安全、缓存或事务边界的统一配置；它适合作为 [feature-oss-web](../feature-oss-web/README.md) 与 [service-oss](../../service/service-oss/README.md) 的底层服务能力，被需要把文件元数据写入关系型数据库的 OSS 场景复用。

## 核心功能

- `DatabaseFileRecorder` 实现 `FileRecorder`：`save`、`update`、`getByUrl`、`delete`、`saveFilePart`、`deleteFilePartByUploadId`。
- 文件首次保存时，将 `FileInfo` 转换为实体并写入数据库，再把生成的实体主键回填到 `fileInfo.setId(...)`。
- 按 URL 查询文件时，从 `FileDetailRepository.findByUrl` 读取记录，再转换为 `FileInfo`；无记录返回 `null`。
- 删除文件记录时按 URL 查找并删除实体，`delete` 方法带有 `@Transactional(rollbackFor = Exception.class)`。
- 分片信息写入 `oss_file_part_detail`，保存后回填分片实体主键；清理时按 `uploadId` 查询并调用 `deleteAllInBatch`。
- `FileDetailService` 实现 `BaseService<FileDetailEntity, String>`，提供通用 CRUD，并提供 `findByPage(FileDetailQuery, Pageable)`。
- `FilePartDetailService` 实现 `BaseService<FilePartDetailEntity, String>`，提供分片实体的通用 CRUD。
- `FileStorageSpringEntityConvert` 在 `FileInfo`/`FilePartInfo` 与实体之间双向转换，并把复杂字段序列化为 JSON 字符串。
- Repository 提供 `FileDetailRepository.findByUrl` 与 `FilePartDetailRepository.findByUploadId`。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`DatabaseFileRecorder`](src/main/java/tutorials4j/feature/oss/component/DatabaseFileRecorder.java) | x-file-storage 的文件记录器实现，负责文件与分片的增删查改 |
| [`FileDetailService`](src/main/java/tutorials4j/feature/oss/service/FileDetailService.java) | 文件详情服务，封装基础 CRUD 与分页查询 |
| [`FilePartDetailService`](src/main/java/tutorials4j/feature/oss/service/FilePartDetailService.java) | 文件分片服务，封装基础 CRUD |
| [`FileDetailQuery`](src/main/java/tutorials4j/feature/oss/service/FileDetailQuery.java) | 文件分页查询条件模型，当前 `addSpec()` 为空实现 |
| [`FileDetailSpecification`](src/main/java/tutorials4j/feature/oss/service/FileDetailSpecification.java) | 文件名、平台、业务对象与时间范围的条件构造工具 |
| [`FileStorageSpringEntityConvert`](src/main/java/tutorials4j/feature/oss/util/FileStorageSpringEntityConvert.java) | 文件模型与持久化实体之间的转换工具 |
| [`FileDetailRepository`](src/main/java/tutorials4j/feature/oss/repository/FileDetailRepository.java) | 文件详情 JPA 仓库，提供按 URL 查询 |
| [`FilePartDetailRepository`](src/main/java/tutorials4j/feature/oss/repository/FilePartDetailRepository.java) | 分片 JPA 仓库，提供按上传 ID 查询 |
| [`ServiceOssFeatureAutoConfiguration`](src/main/java/tutorials4j/feature/oss/autoconfigure/ServiceOssFeatureAutoConfiguration.java) | 自动配置类，扫描 service 与 component 包 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `ServiceOssFeatureAutoConfiguration` | 自动配置本身无显式条件注解 | 扫描 `tutorials4j.feature.oss.service` 与 `tutorials4j.feature.oss.component`，注册服务与 `DatabaseFileRecorder`；加载时输出 trace 日志 |

### 自动配置注册

- 通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册 `tutorials4j.feature.oss.autoconfigure.ServiceOssFeatureAutoConfiguration`。
- 该自动配置**不会扫描 Repository 与实体**：使用方仍需通过 `@EnableJpaRepositories`、`@EntityScan` 接入，仓库示例见 [OssServiceConfiguration](../../service/service-oss/src/main/java/tutorials4j/service/oss/config/OssServiceConfiguration.java)。
- Repository 的扫描基准类为 `QueryRepositoryImpl`，由使用方的 `@EnableJpaRepositories` 指定。
- `DatabaseFileRecorder` 要真正被 x-file-storage 调用，还需要使用方集成 `x-file-storage-spring` 并提供 `FileStorageService`；本工程由 `toolkit-oss` 提供这部分装配。

### 覆盖与关闭

- 本模块没有配置开关或 `@ConditionalOnProperty`；可通过 `spring.autoconfigure.exclude` 排除 `ServiceOssFeatureAutoConfiguration`。
- 当前 `DatabaseFileRecorder` 是普通 `@Component`，自动配置未提供条件替换点；替换记录器时需要调整自动配置排除、组件扫描或自定义装配，避免多个 `FileRecorder` 造成冲突。
- 文件保存表与字段由实体决定；不配置实体扫描和 Repository 时，记录器无法工作。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项。运行所需配置来自使用方与依赖模块：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.datasource.*` | - | 无 | 文件元数据数据库连接，由 Spring Boot 与 Nacos 配置提供 |
| `spring.jpa.*` | - | - | 实体映射、建表与 SQL 显示策略，由 Spring Boot 与 Hibernate 提供 |
| `dromara.x-file-storage.*` | - | 无 | 存储平台与记录器相关配置，由 x-file-storage 提供；具体键以实际版本为准 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.feature</groupId>
    <artifactId>feature-oss-service</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最小接入

使用方需要同时接入实体扫描与仓库扫描。以本工程 `service-oss` 为例：

```java
@EntityScan(basePackages = "tutorials4j.feature.oss.entity")
@EnableJpaRepositories(
    basePackages = "tutorials4j.feature.oss.repository",
    repositoryBaseClass = QueryRepositoryImpl.class)
```

若要启用完整文件存储能力，还需提供 `FileStorageService`（本工程通过依赖 `toolkit-oss` 的 `OssToolkitAutoConfiguration` 启用）以及对应的存储平台配置。

## 依赖关系

- 本模块依赖 `feature-oss-entity` 与 `x-file-storage-core`。
- 转换逻辑依赖 Hutool 的 `BeanUtil`、`Dict`，JSON 序列化使用 `JacksonUtils`，字符串判空使用 Commons Lang3；这些库由上游依赖传递提供。
- 分层关系：`feature-oss-web` 依赖本模块，本模块依赖 `feature-oss-entity`；`feature-oss-api` 是独立的调用契约层，不依赖本模块。
- 运行时配套：`toolkit-oss` 提供 `FileStorageService` 与 `OssComponent`，`service-oss` 负责 Web 层与数据访问装配。

## 注意事项与扩展

- `FileDetailQuery.addSpec()` 为空实现，分页查询虽然能绑定 `filename`、`platform`、`objectId`、`objectType`、`createTimeBegin`、`createTimeEnd`，但这些条件**不会参与实际过滤**，`FileDetailService.findByPage` 目前按无条件分页返回。
- `FileDetailSpecification.createTimeEnd` 使用的是 `greaterThanOrEqualTo` 而非小于等于，即使后续接入也会造成结束时间语义偏离；接入前应修正。
- `DatabaseFileRecorder.update` 直接对转换后的实体调用 `save`，没有像 `save` 那样显式回填主键；依赖 `FileInfo` 已带有实体 ID。
- `save` 恒返回 `true`；`delete` 与 `deleteFilePartByUploadId` 才有显式事务注解。
- 分片查询 `FilePartDetailRepository.findByUploadId` 未声明排序，Web 接口返回顺序即仓库返回顺序。
- JSON 字段（metadata、userMetadata、thMetadata、thUserMetadata、attr、hashInfo）在数据库中是文本，空字符串与 `null` 的反序列化都由转换工具处理。

## 相关文档

- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
