# P6Spy SQL 日志工具包（toolkit-p6spy）

> `yunjiao-source.tutorials4j.toolkit:toolkit-p6spy`：为 P6Spy 提供中文 SQL 日志格式化策略与内置 `spy.properties` 默认配置的轻量适配模块。

## 模块简介

本模块是 toolkit 聚合下的资源型适配层，只有一项 Java 代码和一份 P6Spy 配置，不包含 Spring 自动配置，也不注册任何 Spring Bean。类路径中新增两类内容：格式化策略 `LoggingMessageFormattingStrategy` 与 classpath 根目录的 `spy.properties`。

P6Spy 运行时自行加载 `spy.properties`，其中把 `logMessageFormat` 指向本模块的策略类。是否有 SQL 被拦截，取决于业务应用是否使用 P6Spy 驱动或 `P6DataSource` 包装真实数据源；仅引入本模块不会自动改写 Spring Boot 的数据源。

模块当前依赖 `toolkit-core` 与 `p6spy`，其中 `p6spy` 版本由根 `pom.xml` 的 `p6spy.version` 统一管理，当前为 3.9.1。

## 核心功能

- 提供 `LoggingMessageFormattingStrategy`，实现 P6Spy 的 `MessageFormattingStrategy`，把 SQL 执行信息统一成固定字段顺序的中文日志。
- 输出格式固定为 `[时间] | 连接ID: 连接号 | 耗时: 毫秒数ms | 类别 | SQL: 实际SQL`，时间为带时区的本地时间。
- 内置 `spy.properties` 预置：加载 MySQL/PostgreSQL/SQLite 驱动、使用标准输出 appender、启用属性重载、启用本模块格式化策略。
- 配置文件保留 P6Spy 官方常用项（`modulelist`、`exclude*`、`executionThreshold`、`outagedetection` 等）的注释与默认值，便于按需启用。
- 无配置类、无自动配置、无 Spring 侧扩展点，全部行为由 P6Spy 与 `spy.properties` 决定。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.p6spy.LoggingMessageFormattingStrategy` | P6Spy 日志格式化策略，读取连接 ID、耗时、类别与 SQL，按固定模板生成日志 |
| `src/main/resources/spy.properties` | 模块内置的 P6Spy 配置文件，包含格式化策略、appender、驱动列表等生效项及大量注释项 |
| `pom.xml` | 声明 `toolkit-core` 与 `p6spy` 依赖，无额外构建配置 |
| `src/test` | 当前模块没有测试代码 |

## 自动配置

### 自动配置类

无。模块没有 `@AutoConfiguration`、`@Configuration`、`@Component` 或 `@Bean` 定义，`LoggingMessageFormattingStrategy` 只是普通类。随 `toolkit-core` 传递引入的 `ToolkitAutoConfiguration` 会正常加载，但与本模块的 P6Spy 行为无关。

### 自动配置注册

无。`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 不存在。`spy.properties` 由 Maven 资源打包到 jar 根目录，由 P6Spy 运行时按自身机制读取，不参与 Spring Boot 的条件装配。

### 覆盖与关闭

本模块没有 Spring 开关，也没有可排除的自动配置类。

- 要覆盖内置配置，可在业务应用自身 classpath 根目录放置同名 `spy.properties`；多个同名资源同时存在时，按 classpath 顺序决定实际读取哪一个。
- 要关闭 SQL 拦截，移除本模块并改回原生 JDBC 驱动，或不再使用 P6Spy 驱动、`P6DataSource` 即可；无需改 Spring 配置。
- 也可只调整 P6Spy 选项（如换 appender、调整驱动列表）而不改 Java 代码，但这些改动应通过应用侧覆盖文件或直接调整模块资源完成。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value`，不读取 `application.yml`，也没有配置元数据。配置载体是 P6Spy 的 `spy.properties`。模块内置文件当前实际生效的键如下：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `driverlist` | String | `com.mysql.cj.jdbc.Driver,org.postgresql.Driver,org.sqlite.JDBC` | P6Spy 启动时加载并注册的 JDBC 驱动，逗号分隔；需与项目实际使用的数据库一致 |
| `reloadproperties` | boolean | `true` | 是否检测并重载 `spy.properties`；重载间隔由未显式配置的 `reloadpropertiesinterval` 控制，沿用 P6Spy 默认 60 秒 |
| `appender` | String | `com.p6spy.engine.spy.appender.StdoutLogger` | 日志输出目标，当前直接写标准输出；文件中保留了 `Slf4JLogger`、`FileLogger` 的注释示例 |
| `logMessageFormat` | String | `tutorials4j.toolkit.p6spy.LoggingMessageFormattingStrategy` | 日志格式化策略全限定类名 |
| `databaseDialectDateFormat` | String | `yyyy-MM-dd HH:mm:ss` | 日志中 `java.util.Date` 值的格式，采用 `SimpleDateFormat` 兼容写法 |

其余键（如 `modulelist`、`autoflush`、`logfile`、`append`、`filter`、`exclude`、`excludecategories`、`executionThreshold`、`outagedetection` 等）在文件中以注释形式保留，未设置时按 P6Spy 默认值生效。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-p6spy</artifactId>
    <version>${revision}</version>
</dependency>
```

本仓库根 `pom.xml` 当前 `revision` 为 `4.2.0-v1`（由 `springboot.version` 与 `tutorials4j.version` 组合）。本模块已传递引入 `p6spy`，但不会引入任何 JDBC 驱动依赖；MySQL、PostgreSQL、SQLite 等驱动仍需由业务应用自行提供。

### 最简配置

无需为本模块编写 YAML。只需让数据源经过 P6Spy 驱动，并确保 `spy.properties` 的 `driverlist` 与真实数据库匹配。以 MySQL 为例：

```yaml
spring:
  datasource:
    driver-class-name: com.p6spy.engine.spy.P6SpyDriver
    url: jdbc:p6spy:mysql://localhost:3306/demo
```

也可以保持原 JDBC URL 不变，改用 P6Spy 的 `com.p6spy.engine.spy.P6DataSource` 包装真实数据源。启动后 SQL 日志按内置 `appender` 输出到标准输出。

## 依赖关系

| 依赖 | 说明 |
| --- | --- |
| `toolkit-core` | 模块声明的工具箱基础依赖；当前 P6Spy 源码未直接引用其中类型 |
| `p6spy`（3.9.1） | 提供 `MessageFormattingStrategy`、驱动/数据源实现，并负责加载 `spy.properties` |
| JDBC 驱动 | 由业务应用提供；`driverlist` 中列出的 Driver 类必须在运行时类路径上 |

## 注意事项与扩展

- 格式化方法忽略 P6Spy 传入的 `now`、`prepared`、`url` 参数：时间取 `ZonedDateTime.now()`，SQL 取 `sql` 参数。`sql` 中的绑定变量已由 P6Spy 还原为实际值，因此日志包含真实参数。
- 当前 appender 为 `StdoutLogger`，输出不经过 SLF4J/logback；若需要统一接入日志框架，可在覆盖的 `spy.properties` 中改用 `Slf4JLogger` 或 `FileLogger`。
- `driverlist` 只列出 MySQL、PostgreSQL、SQLite 三类驱动。使用其他数据库或驱动类名不同（如旧版 MySQL 驱动）时，应覆盖该配置并确认驱动在类路径上。
- SQL 中包含绑定参数，可能存在敏感数据泄露与日志量过大的风险；生产环境可结合 P6Spy 的 `filter`、`exclude`、`excludecategories`、`executionThreshold` 控制输出，或在自定义格式化策略中做脱敏。
- 扩展方式：实现 `com.p6spy.engine.spy.appender.MessageFormattingStrategy`，并把 `logMessageFormat` 指向自定义类；也可以继承 `LoggingMessageFormattingStrategy` 覆盖 `formatMessage`。
- 格式化策略只拼接字符串，不主动移除 SQL 中的换行；SQL 自身含换行时输出也会换行。
- 模块没有自动化测试，格式化内容与配置行为以源码和 `spy.properties` 为准。

## 相关文档

暂无
