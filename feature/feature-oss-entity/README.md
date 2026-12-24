# 对象存储实体模块

> 对象存储元数据的 JPA 实体层（artifactId: `feature-oss-entity`），映射 `oss_file_detail` 与 `oss_file_part_detail` 两张表。

## 模块简介

本模块是 `feature-oss-*` 四层结构中的实体层，仅包含两个 JPA 实体及其继承的通用基类能力，不提供 Repository、Service、Controller 或自动配置。

- `FileDetailEntity` 保存文件及其缩略图的完整元数据，映射 `oss_file_detail`。
- `FilePartDetailEntity` 保存分片上传过程中的分片记录，映射 `oss_file_part_detail`。

实体字段与 x-file-storage 的 `FileInfo`、`FilePartInfo` 模型基本对齐，供 [feature-oss-service](../feature-oss-service/README.md) 做持久化转换，并由 [service-oss](../../service/service-oss/README.md) 通过 `@EntityScan`、`@EnableJpaRepositories` 接入 Spring Data JPA。适用于需要把文件元数据保存到关系型数据库、按业务对象关联文件、记录分片信息的场景。

## 核心功能

- `FileDetailEntity` 映射 `oss_file_detail` 表，继承 `BaseEntity<String>`，获得雪花主键、乐观锁与审计字段。
- 文件基础元数据：`url`（非空）、`size`、`filename`、`originalFilename`、`basePath`、`path`、`ext`、`contentType`、`platform`。
- 缩略图元数据：`thUrl`、`thFilename`、`thSize`、`thContentType`、`thFileAcl`；业务关联字段：`objectId`、`objectType`。
- 扩展数据以 JSON 文本存储：`metadata`、`userMetadata`、`thMetadata`、`thUserMetadata`、`attr`、`hashInfo`，`columnDefinition = "text"`。
- 文件 ACL、手动分片上传字段：`fileAcl`、`uploadId`、`uploadStatus`；实体另有 `createTime` 字段用于记录创建时间。
- `FilePartDetailEntity` 映射 `oss_file_part_detail` 表，继承 `BaseIdEntity<String>`，保存 `platform`、`uploadId`、`eTag`、`partNumber`、`partSize`、`hashInfo`、`createTime`。
- 实体类使用 Lombok `@Data` 与 `@EqualsAndHashCode(callSuper = false)`。
- JSON 字段在实体中就是字符串，本模块不包含 JSON 转换逻辑。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`FileDetailEntity`](src/main/java/tutorials4j/feature/oss/entity/FileDetailEntity.java) | 文件详情实体，映射 `oss_file_detail`，含文件、缩略图、业务对象、ACL 与分片上传字段 |
| [`FilePartDetailEntity`](src/main/java/tutorials4j/feature/oss/entity/FilePartDetailEntity.java) | 文件分片详情实体，映射 `oss_file_part_detail` |
| `BaseEntity`（toolkit-data-hibernate） | 提供雪花主键、`version` 乐观锁及创建人/创建时间/修改人/修改时间审计字段 |
| `BaseIdEntity`（toolkit-data-hibernate） | 仅提供雪花主键及 `@PrePersist`、`@PreUpdate`、`@PreRemove` 钩子 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 无 | - | 本模块只包含实体类，不提供 `@AutoConfiguration`，不自动注册任何 Bean |

### 自动配置注册

- 本模块没有 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。
- 实体不会自动被 Spring Boot 扫描；使用方必须自行声明实体扫描范围。`service-oss` 的 [OssServiceConfiguration](../../service/service-oss/src/main/java/tutorials4j/service/oss/config/OssServiceConfiguration.java) 中配置了 `@EntityScan(basePackages = "tutorials4j.feature.oss.entity")`。
- Repository 同样由使用方通过 `@EnableJpaRepositories` 声明，本模块不负责注册。

### 覆盖与关闭

- 本模块没有开关、配置属性或条件装配；是否加载实体取决于使用方的扫描配置。
- 如果不希望这些实体参与持久化，可调整使用方的 `@EntityScan` 范围；但这会影响对象存储功能的数据库持久化。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项。

实体的表名由 `@Table` 硬编码；字段长度、非空、`text` 类型等由 `@Column` 声明。建表方式取决于使用方引入的 JPA 配置。仓库示例的公共配置提供了以下相关项（由 Spring Boot / Hibernate 提供，不属于本模块）：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.jpa.hibernate.ddl-auto` | 字符串 | 示例为 `update` | 使用方可根据环境改为校验或关闭自动建表 |
| `spring.jpa.open-in-view` | 布尔 | 示例为 `false` | 控制是否在请求期间保持 EntityManager |
| `spring.jpa.hibernate.naming.physical-strategy` | 类名 | 示例为 `SuffixUnderscoreNamingStrategy` | 表名/列名映射策略 |
| `spring.jpa.show-sql` | 布尔 | 示例为 `true` | 是否输出 SQL |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.feature</groupId>
    <artifactId>feature-oss-entity</artifactId>
    <version>${revision}</version>
</dependency>
```

使用方需按自身应用配置实体扫描，例如：

```java
@EntityScan(basePackages = "tutorials4j.feature.oss.entity")
```

## 依赖关系

- 本模块依赖 `feature-core` 与 `toolkit-data-hibernate`；后者提供 `BaseEntity`、`BaseIdEntity`、JPA 基础依赖与雪花主键生成能力。
- `feature-oss-service` 依赖本模块并负责实体到 `FileInfo` / `FilePartInfo` 的转换与持久化；`feature-oss-web` 通过服务层间接使用实体。
- `feature-oss-api` 也声明了对本模块的依赖，但接口层源码没有直接引用实体类。

## 注意事项与扩展

- `FileDetailEntity` 同时存在实体自有的 `createTime` 与 `BaseEntity` 的 `createdDate`/`lastModifiedDate` 审计字段，两者含义不同，查询时应使用实际存在的字段名。
- `url` 声明为非空，但实体中没有声明唯一约束；如果出现重复 URL，按 URL 查询可能返回多条记录，相关 Repository 的 `Optional` 查询会受影响。
- 实体类未声明索引、级联关系或数据库迁移脚本；索引与表结构变更需由部署侧管理。
- `@EqualsAndHashCode(callSuper = false)` 与基类的基于主键的 `equals`/`hashCode` 可能产生不同的相等性语义，新增实体或比较逻辑时需注意。
- 扩展字段增加后，需要同步更新数据库表结构，并同步检查 `feature-oss-service` 中的实体转换逻辑。

## 相关文档

- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
