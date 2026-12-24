# MyBatis-Plus 数据工具包

> `toolkit-data-mybatis-plus`：为 Spring Boot 4.2 下的 MyBatis-Plus 应用自动装配审计字段填充、雪花主键与分页/乐观锁/防全表操作拦截器链。

## 模块简介

本模块是 toolkit 数据访问体系的 MyBatis-Plus 实现，依赖 `toolkit-data`、`mybatis-plus-jsqlparser` 与 `mybatis-plus-spring-boot4-starter`。它不包含业务实体、Mapper 接口或 Mapper 扫描逻辑，而是通过一个自动配置类把 MyBatis-Plus 常用的基础设施接起来：审计字段 `MetaObjectHandler`、全局主键生成器、以及按顺序组装的 `MybatisPlusInterceptor`。

拦截器链由可扩展的 `MybatisPlusInterceptorCustomizer` 构成：模块内置分页（顺序 100）、乐观锁（顺序 200）、防全表更新/删除（顺序 300）三个自定义器，业务方只需再提供一个带 `getOrder()` 的自定义器 Bean，即可插入到链中合适的位置。配置项只有一个 `db-type`，用于选择分页方言；模块没有 `enabled` 开关或单项拦截器开关。

## 核心功能

- 绑定 `tutorials4j.toolkit.data.mybatis-plus.db-type`，默认 `DbType.MYSQL`，并传给 `PaginationInnerInterceptor`。
- 注册 `AuditMetaObjectHandler`，插入时填充创建人、创建时间、最后修改时间，更新时填充最后修改人、最后修改时间。
- 注册 `IdentifierMybatisPlusPropertiesCustomizer`，把 MyBatis-Plus 全局 `IdentifierGenerator` 设置为 `SnowflakeIdentifierGenerator`。
- 注册 `MybatisPlusInterceptor`，收集 `ObjectProvider<MybatisPlusInterceptorCustomizer>` 的有序流并依次调用 `custom(interceptor)`。
- 内置三个拦截器自定义器：`PaginationInnerInterceptorCustomizer`（100）、`OptimisticLockerInterceptorCustomizer`（200）、`BlockAttackInterceptorCustomizer`（300）。
- 用户已提供 `MetaObjectHandler` 或 `MybatisPlusInterceptor` 时，对应自动配置 Bean 退让（`@ConditionalOnMissingBean`）。
- `MybatisPlusInterceptorCustomizer` 默认顺序为 `Ordered.LOWEST_PRECEDENCE`，并提供 `getInterceptorClass()` 声明其负责的内部拦截器类型（当前装配流程不读取该元数据）。
- 通过 `AutoConfiguration.imports` 自动装配，不需要手工创建上述 Bean。

## 核心类与目录

以下类均位于 `tutorials4j.toolkit.data.mybatisplus` 下。

| 类/包 | 说明 |
| --- | --- |
| `autoconfigure.MybatisPlusDataToolkitAutoConfiguration` | 自动配置类；注册审计处理器、主键生成器自定义器、拦截器及三个内置拦截器自定义器 |
| `autoconfigure.MybatisPlusDataToolkitProperties` | 绑定 `tutorials4j.toolkit.data.mybatis-plus`，仅含 `dbType` 字段 |
| `component.AuditMetaObjectHandler` | 审计字段自动填充处理器，账号取自 `SecurityUtils.getAccount()` |
| `component.IdentifierMybatisPlusPropertiesCustomizer` | 将全局 `IdentifierGenerator` 替换为雪花实现的 `MybatisPlusPropertiesCustomizer` |
| `interceptor.MybatisPlusInterceptorCustomizer` | 函数式扩展接口，继承 `Ordered`；向 `MybatisPlusInterceptor` 追加内部拦截器 |
| `interceptor.PaginationInnerInterceptorCustomizer` | 顺序 100；添加指定 `DbType` 的 `PaginationInnerInterceptor` |
| `interceptor.OptimisticLockerInterceptorCustomizer` | 顺序 200；添加 `OptimisticLockerInnerInterceptor` |
| `interceptor.BlockAttackInterceptorCustomizer` | 顺序 300；添加 `BlockAttackInnerInterceptor`，拦截无 `WHERE` 的更新/删除 |
| `support.SnowflakeIdentifierGenerator` | 同时在 `nextId()`、`nextUUID()` 中使用 `SnowflakeUtils` 的主键生成器 |
| `src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 自动配置注册清单 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.data.mybatisplus.autoconfigure.MybatisPlusDataToolkitAutoConfiguration` | 无类级 `@Conditional*` 条件；仅在 `MetaObjectHandler`、`MybatisPlusInterceptor` 两个 `@Bean` 方法上使用 `@ConditionalOnMissingBean` | `@EnableConfigurationProperties(MybatisPlusDataToolkitProperties.class)`；注册 `AuditMetaObjectHandler`、`IdentifierMybatisPlusPropertiesCustomizer`、`MybatisPlusInterceptor`，以及分页、乐观锁、防全表操作三个自定义器 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中登记：

```text
tutorials4j.toolkit.data.mybatisplus.autoconfigure.MybatisPlusDataToolkitAutoConfiguration
```

引入依赖后由 Spring Boot 自动加载，无需 `@Import`。MyBatis-Plus starter 自身的 `MybatisPlusProperties`、Mapper 扫描与全局配置仍由 `mybatis-plus-spring-boot4-starter` 负责。

### 覆盖与关闭

- 声明任意 `MetaObjectHandler` Bean 后，`auditMetaObjectHandler()` 因 `@ConditionalOnMissingBean` 不再创建。
- 声明任意 `MybatisPlusInterceptor` Bean 后，自动配置的拦截器不再创建且不会组装任何内置拦截器；三个内置自定义器仍会作为 Bean 注册，但不会作用于自定义拦截器（测试已验证自定义拦截器中的内部拦截器列表为空）。
- 追加自定义拦截器：提供 `MybatisPlusInterceptorCustomizer` Bean 并实现 `getOrder()`。顺序号小于 100 会在内置拦截器之前执行，测试中以 50 验证。
- 本模块没有分页/乐观锁/防全表操作的单独开关，也没有 `enabled` 属性。要移除某个内置拦截器，只能替换整个 `MybatisPlusInterceptor` Bean，或排除本自动配置后自行创建拦截器。
- 可用 `spring.autoconfigure.exclude=tutorials4j.toolkit.data.mybatisplus.autoconfigure.MybatisPlusDataToolkitAutoConfiguration` 完全关闭自动配置。
- `IdentifierMybatisPlusPropertiesCustomizer` 没有退让条件，始终把全局主键生成器设为雪花实现。若需改用其它生成器，建议排除本自动配置后自行注册 `MybatisPlusPropertiesCustomizer`，避免多个自定义器的覆盖顺序不可控。

## 配置项

自有属性类 `MybatisPlusDataToolkitProperties` 只有 1 个字段，完整列举如下：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.data.mybatis-plus.db-type` | `com.baomidou.mybatisplus.annotation.DbType` | `mysql`（`DbType.MYSQL`） | 分页拦截器使用的数据库类型；测试覆盖 `h2`、`postgresql`，非法值会导致上下文启动失败 |

补充说明：

- 属性前缀来自 `PropertyConsts.PROPERTY_TOOLKIT_DATA_MYBATIS_PLUS`，即 `tutorials4j.toolkit.data.mybatis-plus`；生成的配置元数据也以 `db-type` 为唯一属性。
- `db-type` 只传给 `PaginationInnerInterceptor`，不用于数据源识别，也不是 MyBatis-Plus 全局数据库类型设置。
- `mybatis-plus.*` 下的属性由 starter 的 `MybatisPlusProperties` 绑定，本模块既不声明也不覆盖它们。
- 雪花 ID 参数不属于 Spring 配置：`SnowflakeUtils` 读取 JVM 系统属性 `TUTORIALS4J_WORKER_ID` 与 `TUTORIALS4J_DATACENTER_ID`，未配置或值非法时均使用默认值 `1`，需要通过 `-D` 设置。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-data-mybatis-plus</artifactId>
    <version>${revision}</version>
</dependency>
```

该依赖传递引入 `toolkit-data`、`mybatis-plus-jsqlparser`、`mybatis-plus-spring-boot4-starter` 以及 `toolkit-core`（`SnowflakeUtils`、`SecurityUtils` 等）。根 POM 将 MyBatis-Plus 版本统一为 `3.5.15`。

### 最简配置

只需配置数据源；`db-type` 默认 `mysql`，非 MySQL 数据库时显式修改：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/demo
    username: root
    password: secret
tutorials4j:
  toolkit:
    data:
      mybatis-plus:
        db-type: mysql
```

实体按 MyBatis-Plus 常规方式声明，并为审计字段标注 `fill`，例如：

```java
@TableName("demo")
public class DemoEntity {
    @TableId
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdDate;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String lastModifiedBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Instant lastModifiedDate;
}
```

Mapper 仍需应用自行通过 `@MapperScan` 等方式扫描；本模块不注册实体或 Mapper。使用 `IdType.ASSIGN_ID` 时，主键由本模块的雪花生成器生成。

## 依赖关系

- `toolkit-data`：数据模块公共实体契约、错误码与 JPA 转换器。
- `mybatis-plus-jsqlparser`：为分页等依赖 JSqlParser 的 MyBatis-Plus 插件提供 SQL 解析能力。
- `mybatis-plus-spring-boot4-starter`：MyBatis-Plus 的 Spring Boot 4 自动配置、Mapper 扫描与 `MybatisPlusProperties`。
- `toolkit-core`（传递）：`SnowflakeUtils`、`SecurityUtils`、`PropertyConsts`；`spring-security-core` 随之传递，仅用于读取安全上下文。
- `toolkit-data` 以 runtime 作用域传递 MySQL、PostgreSQL、SQLite 驱动；使用其它数据库时需自行调整驱动依赖。

## 注意事项与扩展

- 审计填充依赖实体字段上的 `@TableField(fill = ...)` 与字段名匹配。`insertFill` 填充 `createdBy`、`createdDate`、`lastModifiedDate`，不填充 `lastModifiedBy`；`updateFill` 填充 `lastModifiedBy`、`lastModifiedDate`。所有填充均为 strict 策略，只填充 `null` 字段，不覆盖已有值。
- 测试记录了一个当前实现细节：`lastModifiedBy` 需标注 `FieldFill.INSERT_UPDATE` 才能在更新时被 `updateFill` 填充，标注 `FieldFill.UPDATE` 不会被填充；实体设计时需按此声明。
- 审计人取自 `SecurityUtils.getAccount()`，未过滤匿名认证；上下文中存在 `AnonymousAuthenticationToken` 时可能写入 `anonymousUser`。需要严格语义时应自定义 `MetaObjectHandler`（提供该 Bean 后自动配置会退让）。
- `IdentifierMybatisPlusPropertiesCustomizer` 只替换生成器，不修改 MyBatis-Plus 的 `IdType` 策略；仅在实体或全局配置使用 `ASSIGN_ID` 等需要生成器的策略时生效。
- `SnowflakeIdentifierGenerator.nextUUID()` 返回雪花 ID 的数字字符串，并非 UUID；同时支持数值型与字符串型主键，两者共用同一雪花序列。
- 自定义 `MybatisPlusInterceptorCustomizer` 时，注意内置顺序为 100、200、300；默认 `Ordered.LOWEST_PRECEDENCE` 会排在最后。`getInterceptorClass()` 当前仅作为类型声明元数据，不参与去重或装配。
- 三个内置自定义器没有条件装配。替换 `MybatisPlusInterceptor` 会导致它们全部失效；仅想关闭某一种拦截器时需自行构建拦截器链。
- 分页插件要求正确设置 `db-type`；值非法时 Spring Boot 绑定失败并阻止上下文启动。使用非默认数据库时应显式覆盖为对应 `DbType` 枚举值。
- 本模块不负责 `@MapperScan`、`@EntityScan`、表结构初始化或数据源配置，这些由应用与 MyBatis-Plus starter 完成。

## 相关文档

- [019-数据模块-MyBatis-Plus 拦截器扩展设计：基于函数式接口与 Spring 自动装配](../../docs/blog/019.md)
- [022-数据模块-基于雪花算法的 MyBatis-Plus 主键生成器设计与实现](../../docs/blog/022.md)
- [026-数据模块-基于 MyBatis Plus 的企业级数据访问框架设计与实现](../../docs/blog/026.md)

上述文章基于较早实现，文中的类名（如 `DefaultIdentifierGenerator`、`InnerInterceptorSupplier`、`DataMybatisPlusConfiguration`）、属性前缀（如 `tutorials4j.data.mybatis-plus`）以及分项拦截器开关与当前代码不一致，实际配置以本 README 为准。
