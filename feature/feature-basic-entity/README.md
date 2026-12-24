# 基础功能实体模块

> `feature-basic-entity`：基础功能（公司、系统配置、字典类型、字典数据）的共享 JPA 实体、DTO/VO 与缓存名称常量，供基础服务、接口和 Web 模块复用。

## 模块简介

本模块是 `feature-basic-*` 四层结构中的实体层，只包含实体、传输对象、视图对象与常量，不包含 Repository、Service、Controller 或自动配置。它依赖 `feature-core` 与 `toolkit-data-hibernate`，其模型被 `feature-basic-service`、`feature-basic-api` 与 `feature-basic-web` 复用，其中 Web 层经服务模块传递引用。

四个实体都继承 `BasicEntity`，并间接继承 `toolkit-data-hibernate` 的 `BaseEntity<String>`：主键使用雪花算法生成，带乐观锁版本号、创建/修改时间与操作人审计字段；`BasicEntity` 再补充 `reserved`、`enabled` 两个 `YesNoEnum` 状态字段。持久化前回调负责补默认值，删除前回调负责拦截保留数据。

## 核心功能

- `BasicEntity` 为所有业务实体提供 `reserved`（默认 `no`）与 `enabled`（默认 `yes`），字段使用 `YesNoEnum` 以字符串持久化；`prePersist` 补默认值，`preRemove` 在 `reserved=yes` 时抛出 `RESERVED_DATA_CAN_NOT_REMOVE`。
- `CompanyEntity` 对应表 `basic_company`，`organizeCode` 上有唯一约束 `basic_company_uni1`；保存组织机构编码、名称、简称、公司性质、所属行业、成立时间、联系方式、开户银行、经营范围等公司资料。
- `ConfigEntity` 对应表 `basic_config`，为 `code`、`category` 建立索引 `basic_config_idx1`、`basic_config_idx2`；保存配置名称、编码、值、分类与描述。
- `DictTypeEntity` 对应表 `basic_dict_type`，编码全局唯一（`basic_dict_type_uni1`），通过 `parent` 自关联组成树；`isTree` 标识是否为树形字典类型，`fullName` 由父级完整名称与当前名称以 `/` 拼接，`children` 与 `dictDataList` 按 `ordered` 升序。
- `DictDataEntity` 对应表 `basic_dict_data`，`dict_type_id + code` 唯一（`basic_dict_data_uni1`），为 `code`、`parent_id`、`dict_type_id` 建立索引；`parent` 为 `CascadeType.REMOVE`，`jsonData` 通过 `MapAttributeConverter` 以 JSON 字符串存储，`fullName` 在新增和更新时维护。
- DTO 使用 Jakarta Validation 声明必填约束，例如 `CompanyDTO` 的 `organizeCode`/`name`、`ConfigCreateDTO` 的 `code`、`DictDataDTO` 的 `name`/`code`/`dictTypeId`、`DictTypeDTO` 的 `name`/`code`/`isTree`。
- VO 提供实体转换方法：`CompanyVO.of`、`ConfigVO.of`、`DictTypeVO.of`、`DictDataVO.of`；`DictDataVO` 额外生成 `label`（`名称[编码]`）、`value` 与 `disabled`，并可与 `DictTypeVO` 一起通过 Hutool `TreeUtil` 构建树节点。
- `BasicFeatureConsts` 定义三个 Spring Cache 缓存名：`basic-company`、`basic-config`、`basic-dict-data`，供服务模块的 `@Cacheable` 使用。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `entity.BasicEntity` | 实体抽象基类，提供保留标记、启用状态、持久化默认值与删除保护 |
| `entity.CompanyEntity` | 公司实体，映射 `basic_company` 表 |
| `entity.ConfigEntity` | 系统配置实体，映射 `basic_config` 表 |
| `entity.DictTypeEntity` | 字典类型实体，支持父子树与字典数据列表 |
| `entity.DictDataEntity` | 字典数据实体，支持父级、扩展 JSON 与完整名称 |
| `model.BasicVO` | 基础视图对象，继承 `BaseVO<String>` 并承载 `reserved`/`enabled` |
| `model.CompanyDTO` / `CompanyVO` | 公司新增更新参数与查询视图，VO 提供 `of(CompanyEntity)` |
| `model.ConfigCreateDTO` / `ConfigUpdateDTO` / `ConfigVO` | 配置创建、更新参数与视图；更新 DTO 不含配置编码 |
| `model.DictTypeDTO` / `DictTypeVO` | 字典类型参数与视图，VO 提供列表转换及 `toTree` |
| `model.DictDataDTO` / `DictDataVO` | 字典数据参数与视图，VO 提供派生字段、`withDictType` 与 `toTree` |
| `BasicFeatureConsts` | 缓存名称常量接口 |

## 自动配置

### 自动配置类

本模块没有自动配置类，`src/main/resources` 下也没有 `AutoConfiguration.imports`。它只是实体与模型依赖库，引入后不会自动注册 Bean。

### 自动配置注册

无。

### 覆盖与关闭

无自动配置可关闭，也没有配置开关。实体不会被自动扫描，宿主需通过 `@EntityScan` 显式注册 `tutorials4j.feature.basic.entity`（本工程 `service-system` 已这样配置）。`BasicEntity` 的默认值与删除约束写在持久化回调里，如需改变语义只能修改实体或增加自定义 JPA 监听器，不能通过配置覆盖。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。相关行为由标准 JPA/Hibernate 与 Jackson 配置及宿主扫描决定：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.jpa.*` | 多种 | Spring Boot 默认 | 数据源、方言、DDL 与物理命名策略由宿主决定；实体映射以注解为准 |
| `spring.jackson.*` | 多种 | Spring Boot 默认 | DTO/VO 的 JSON 序列化及枚举输出由宿主决定 |
| 无自有配置项 | - | - | 本模块没有 `@ConfigurationProperties`、`@Value` 或开关 |

实际表结构/列名受宿主 Hibernate 物理命名策略影响，本模块不包含 DDL 或初始化 SQL，表名与约束以实体注解为准。

## 快速开始

### Maven 依赖

```xml
<dependency>
  <groupId>yunjiao-source.tutorials4j.feature</groupId>
  <artifactId>feature-basic-entity</artifactId>
  <version>${revision}</version>
</dependency>
```

### 最简配置

本模块没有 yaml 配置项，宿主只需扫描实体所在包并具备 JPA 数据源：

```java
@Configuration
@EntityScan(basePackages = "tutorials4j.feature.basic.entity")
class BasicEntityConfiguration {
}
```

若同时使用 `feature-basic-service`，还需为 `tutorials4j.feature.basic.repository` 配置 `@EnableJpaRepositories`，见[服务模块 README](../feature-basic-service/README.md)。

## 依赖关系

```text
feature-core ─────────────┐
toolkit-data-hibernate ───┴─ feature-basic-entity ─┬─ feature-basic-service ─ feature-basic-web ─ service-system
                                                   └─ feature-basic-api ─ service-test
```

`feature-basic-entity` 被服务层与接口层同时依赖；Web 层不直接引用本模块即可获得传递依赖。实体基类、VO 基类、主键生成器与 `MapAttributeConverter` 来自 `toolkit-*` 模块。

## 注意事项与扩展

- `reserved=yes` 的数据在删除时会由 `BasicEntity.preRemove` 拒绝，适用于所有四个实体；批量删除前需先确认保留标记。
- `DictDataEntity.parent` 标注了 `CascadeType.REMOVE`，删除父字典数据会级联删除子数据，子数据若为保留数据仍会触发删除保护，操作前应确认影响范围。
- `DictTypeEntity` 与 `DictDataEntity` 的 `fullName` 只在持久化回调中计算；直接修改父级名称不会自动刷新已持久化子节点的 `fullName`。
- `DictDataVO.disabled` 的当前实现取 `YesNoEnum.isTrue(enabled)`，即 `enabled=yes` 时值为 `true`，与字段名语义相反；前端消费该字段前应以源码和实际返回为准。
- `DictTypeVO.toTree`、`DictDataVO.toTree` 使用 `TreeUtil` 按 `parentId` 组装，`rootId` 传 `null`；未排序，节点 `ordered` 非空时作为权重写入。
- `BasicVO` 继承 `BaseVO<String>` 的主键与审计字段，但不包含实体乐观锁 `version`；需要版本号时需自行扩展 VO。
- 实体的 `@Column` 未指定列名，物理列名依赖宿主的命名策略；不要按本模块源码假定数据库列名。

## 相关文档

- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
- [011-数据模块-基于雪花算法的 Hibernate 分布式主键生成器设计与实现](../../docs/blog/011.md)
