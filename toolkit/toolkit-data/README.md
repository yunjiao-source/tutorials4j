# 数据通用模块

> `toolkit-data`：提供数据层通用实体/VO 接口、JPA 属性转换器、Criteria 查询工具与数据错误码，是 Hibernate、MyBatis-Plus 实现模块的公共基础。

## 模块简介

`toolkit-data` 是 toolkit 数据访问体系的公共抽象模块。它不绑定具体 ORM，而是用 `Entity`、`IdEntity`、`AuditingEntity`、`VersionEntity` 等接口描述实体应具备的主键、审计与版本能力，用 `BaseIdVO`、`BaseVO` 统一视图对象的主键和审计字段。

模块还提供 JPA 属性转换器和 Criteria 查询工具：`ListAttributeConverter`、`MapAttributeConverter` 将集合字段以 JSON 文本形式持久化；`JPAUtils` 复用 `Root` 上已有的连接并构造模糊查询字符串。`DataErrorCode` 统一数据访问错误码。

本模块依赖 `toolkit-json`，对 `jakarta.persistence-api` 使用 `provided` 作用域，并引入 `spring-jdbc` 以及 MySQL、PostgreSQL、SQLite 驱动（runtime）。它没有自动配置类，必须由 JPA/Hibernate 或 MyBatis-Plus 工程作为依赖引入后才能发挥作用。

## 核心功能

- 定义 `Entity` 标记接口与 `IdEntity<ID>`，提供 `getId()`、`setId()` 以及按主键是否为 `null` 判断新实体的 `isNew()`。
- 定义 `AuditingEntity`，统一创建人、创建时间、最后修改人、最后修改时间的访问方式。
- 定义 `VersionEntity`，统一乐观锁版本号的访问方式。
- 提供 `BaseIdVO<ID>` 与 `BaseVO<ID>`，分别封装主键和完整的审计字段，供接口返回对象继承。
- 提供 `ListAttributeConverter`，将 `List<String>` 与 JSON 字符串互转。
- 提供 `MapAttributeConverter`，将 `Map<String,String>` 与 JSON 字符串互转。
- 提供 `JPAUtils.join/innerJoin/leftJoin/rightJoin`，复用同属性、同连接类型的已有连接；提供 `like` 构造 `%value%`。
- 提供 `DataErrorCode.RESERVED_DATA_CAN_NOT_REMOVE`、`FIND_ENTITY_NOT_EXISTS` 两个错误码。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.data.domain.Entity` | 可序列化的实体标记接口 |
| `...domain.IdEntity` | 带泛型主键的实体接口，默认以主键判空判断新建 |
| `...domain.AuditingEntity` | 审计字段接口 |
| `...domain.VersionEntity` | 乐观锁版本字段接口 |
| `...domain.BaseIdVO` | 仅含主键的 VO 基类 |
| `...domain.BaseVO` | 含主键与创建/修改审计字段的 VO 基类 |
| `...convert.ListAttributeConverter` | `List<String>` ↔ JSON 的 JPA 转换器 |
| `...convert.MapAttributeConverter` | `Map<String,String>` ↔ JSON 的 JPA 转换器 |
| `...util.JPAUtils` | Criteria 连接复用与 LIKE 字符串构造工具 |
| `...exception.DataErrorCode` | 数据模块错误码枚举 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 无 | - | 本模块不包含 `@AutoConfiguration` 类，也没有 Spring Bean 注册逻辑 |

### 自动配置注册

`src/main/resources` 下没有 `AutoConfiguration.imports`。本模块的生效方式是被动使用：

- 领域接口和 VO 通过继承或实现直接使用。
- JPA 转换器由实体字段上的 `@Convert` 引用后生效；类上仅标注 `@Converter`，未设置 `autoApply`。
- `JPAUtils` 为静态方法，无需注册 Bean。
- `DataErrorCode` 由业务或实现模块通过 `ErrorCode.throwed()` 使用。

### 覆盖与关闭

本模块没有自动配置，也无需覆盖或关闭。若需要不同 JSON 结构或空值语义，可为实体编写自定义 `AttributeConverter` 并通过 `@Convert` 替换默认转换器。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`，也不读取 Spring Boot/第三方配置。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| 无 | - | - | 本模块不读取任何配置项 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-data</artifactId>
    <version>${revision}</version>
</dependency>
```

该依赖会传递引入 `toolkit-json`；`jakarta.persistence-api` 为 `provided`，JPA 应用应通过 JPA Starter 提供运行时实现。

### 最简配置

本模块无需 YAML 配置。使用 JPA 属性转换器时，在实体字段上显式声明：

```java
@Convert(converter = ListAttributeConverter.class)
@Column(columnDefinition = "text")
private List<String> tags;
```

领域实体可直接实现 `IdEntity`、`AuditingEntity`、`VersionEntity`，接口返回对象可继承 `BaseIdVO` 或 `BaseVO`。

## 依赖关系

- 本工程模块：`toolkit-json`（`GsonUtils`、`ObjectMapperCreator` 等 JSON 能力）、`toolkit-core`（传递依赖，错误码与常量）。
- 关键第三方库：`jakarta.persistence-api`（provided）、`spring-jdbc`、Commons Lang。
- 运行时驱动：`mysql-connector-j`、`postgresql`、`sqlite-jdbc`；连接池 `HikariCP`、`druid`、`commons-dbcp2` 均为 `provided`。
- 具体 ORM 由 `toolkit-data-hibernate` 或 `toolkit-data-mybatis-plus` 引入。

## 注意事项与扩展

- `MapAttributeConverter` 的 Javadoc 描述为 `Map<String,Object>`，但实际实现是 `AttributeConverter<Map<String,String>, String>`；字段类型必须匹配，否则无法绑定。
- 两个转换器均只在 entity 到数据库方向把空集合转成 `null`，从未设置数据库值，因此数据库中的 `null` 与 JSON 空集合无法区分。
- `ListAttributeConverter`、`MapAttributeConverter` 使用 `toolkit-json` 的 `GsonUtils` 完成 JSON 序列化，不读取 Spring Boot 的 Jackson 配置。
- `JPAUtils.join` 只在 `root.getJoins()` 中查找同属性名、同 `JoinType` 的连接并复用，不会检查嵌套连接。
- `BaseVO`、`BaseIdVO` 只是普通 POJO，不参与 JPA 审计自动填充；审计字段仍需实体侧维护或手动赋值。
- `IdEntity.isNew()` 仅以主键是否为 `null` 判断，不参考数据库中的存在性；与 Spring Data `JpaMetamodelEntityInformation` 的持久化判断无直接关系。

## 相关文档

- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
