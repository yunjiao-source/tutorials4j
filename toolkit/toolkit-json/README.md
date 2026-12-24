# 工具箱 JSON 模块（toolkit-json）

> `yunjiao-source.tutorials4j.toolkit:toolkit-json`：基于 Jackson 3 与 Gson 的 JSON 工具集，提供 `ObjectMapper` 创建器、白名单约束的多态类型能力和默认 `Long` 字符串序列化模块。

## 模块简介

toolkit-json 解决两类问题：一是为 Spring Boot 应用提供统一的 JSON 读写门面与可复用的 `ObjectMapper` 创建器；二是通过类型白名单约束 Jackson 的默认多态反序列化，降低开启 default typing 后的安全风险。

模块位于 toolkit 基础层，依赖 toolkit-core。工程中 toolkit-data、toolkit-cache-redis、toolkit-bus 等模块直接依赖它。其数据绑定使用 Jackson 3（包名 `tools.jackson`），多态注解仍使用 `com.fasterxml.jackson.annotation.JsonTypeInfo`。

适用场景：需要全局把 `Long`/`long` 输出为字符串以避免前端 JavaScript 数值溢出、需要从容器 `ObjectMapper` 派生独立的多态 mapper、或需要通过 Gson 进行轻量 JSON 解析的 Spring Boot 应用。

## 核心功能

- `ToolkitSimpleModule` 把 `Long` 与 `long` 注册为字符串序列化器（`ToStringSerializer`），避免大整数在前端精度丢失；`Integer`、`int` 等仍按数字输出。
- `ToolkitSimpleModule` 实现 `Ordered`，模块顺序返回 100；模块以 `ToolkitSimpleModule.class.getName()` 作为名创建一个 Jackson `SimpleModule`。
- `JacksonUtils` 是带静态单例 `instance` 的工具类，封装对象与字符串互转、`JsonNode` 读写、`Map`/`List`/`Set`/数组反序列化、`TypeReference`/`JavaType` 读取以及 `convertValue`、`treeToValue`、`createParser` 等操作。
- `ObjectMapperCreator` 实现 core 的 `BeanCreator<ObjectMapper>`：`getInstance()` 懒创建并缓存一个启用默认多态类型的 mapper，`newInstance()` 基于已创建的 mapper 拷贝新实例，`getBeanClass()` 返回 `ObjectMapper.class`。
- 多态 mapper 使用 `activateDefaultTyping(typeValidator, DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY)`，并通过 `BasicPolymorphicTypeValidator` 只允许类名命中白名单的子类型。
- `JsonTypeWhiteListLoader` 在单例初始化完成后扫描 `classpath*:/META-INF/tutorials4j/json-type-white-list.conf`，合并所有资源，忽略空行与 `#` 注释并去除首尾空白。
- 白名单匹配同时支持精确匹配与前缀匹配：类名等于条目或以条目开头即视为允许；模块自带条目为 `java.util.` 与 `tutorials4j.toolkit.core.model.UserModel`。
- `GsonUtils` 提供基于 Gson 的解析与序列化能力；默认单例的 `GsonBuilder` 配置了 `enableComplexMapKeySerialization()`、`serializeNulls()`、`disableHtmlEscaping()`，也可用 `create(Supplier<GsonBuilder>)` 自定义实例。
- 自动配置一次性注册 `ToolkitSimpleModule`、`ObjectMapperCreator`、`JsonTypeWhiteListLoader` 与 `JacksonUtils` 四个 Bean。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `autoconfigure.JsonToolkitAutoConfiguration` | 注册 JSON 模块、`ObjectMapper` 创建器、白名单加载器与 `JacksonUtils` |
| `component.ToolkitSimpleModule` | 将 `Long`/`long` 序列化为字符串的 Jackson 模块，`getOrder()` 为 100 |
| `component.ObjectMapperCreator` | 基于容器 `ObjectMapper` 派生启用 default typing 的 mapper |
| `component.JsonTypeWhiteListLoader` | 加载并查询多态类型白名单 |
| `util.JacksonUtils` | Jackson 静态单例工具类 |
| `util.GsonUtils` | Gson 工具类，支持默认单例与自定义构造 |
| `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 自动配置注册文件 |
| `src/main/resources/META-INF/tutorials4j/json-type-white-list.conf` | 模块默认的类型白名单 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.json.autoconfigure.JsonToolkitAutoConfiguration` | 没有 `@Conditional*` 条件；创建 Bean 时需要容器中存在 `tools.jackson.databind.ObjectMapper`（Bean 方法参数注入，未加 `@ConditionalOnBean`） | 注册 `ToolkitSimpleModule`、`JsonTypeWhiteListLoader`、`ObjectMapperCreator(ObjectMapper, JsonTypeWhiteListLoader)`；将 `ObjectMapperCreator.getObjectMapper()` 注入 `JacksonUtils.instance` 后返回该单例 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册了 `tutorials4j.toolkit.json.autoconfigure.JsonToolkitAutoConfiguration`。

### 覆盖与关闭

模块没有 `@ConditionalOnMissingBean`，也没有配置开关。容器中直接声明同类型的 `ObjectMapperCreator`、`JacksonUtils` 或 `JsonTypeWhiteListLoader` 不会让自动配置退让；需要替换时应排除自动配置后自行装配：

```yaml
spring:
  autoconfigure:
    exclude: tutorials4j.toolkit.json.autoconfigure.JsonToolkitAutoConfiguration
```

`ToolkitSimpleModule` 目前只以 Bean 形式暴露，模块源码没有显式调用 `ObjectMapper` 的 `addModule`；实际注册依赖 Spring Boot 的 Jackson 自动配置收集 `tools.jackson.databind.Module` Bean。若业务完全替换了容器 `ObjectMapper`，需要自行保证该模块被加入。`ObjectMapper` 本身仍可通过 Spring Boot 标准方式定制或替换，`ObjectMapperCreator` 会拷贝容器中的实例。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value` 配置项，也不读取自有 YAML 键。它使用 Spring Boot 提供的标准 Jackson 自动配置与 `spring-boot-starter-json` 相关能力（来源：Spring Boot）；基础 `ObjectMapper` 由 Spring Boot 自动配置提供或由业务自定义。

多态白名单不是 Spring 配置项，而是 classpath 文件：可在业务模块的 `src/main/resources/META-INF/tutorials4j/json-type-white-list.conf` 中追加条目，多份同名资源会被合并加载。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-json</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

本模块不需要任何 YAML 配置。只要应用中有 `tools.jackson.databind.ObjectMapper` Bean（引入 `spring-boot-starter-json` 或 Web Starter 后由 Spring Boot 自动配置），自动配置即可工作。

如需使用受白名单约束的默认多态 mapper，在业务资源中追加白名单条目，例如：

```text
# src/main/resources/META-INF/tutorials4j/json-type-white-list.conf
java.util.
com.example.dto.
```

应用 classpath 中如有多个 JAR 提供同名文件，`classpath*` 会合并全部条目；条目按前缀匹配，应尽量写完整类名，避免使用过宽前缀。

## 依赖关系

- 本工程模块：`toolkit-core`（使用 `BeanCreator`、`DefaultConsts` 等）。
- 关键第三方库：`spring-boot-starter-json`（提供 Jackson 3 数据绑定与 Boot 自动配置）、`com.google.code.gson:gson`、`tools.jackson.module:jackson-module-kotlin`，以及经 `toolkit-core` 传递的 `com.fasterxml.jackson.core:jackson-annotations`。

## 注意事项与扩展

- 自动配置会把 `ObjectMapperCreator.getObjectMapper()` 注入 `JacksonUtils`，而不是 `getInstance()`；因此 `JacksonUtils` 使用容器原始 mapper，默认多态能力需要显式通过 `ObjectMapperCreator.getInstance()` 获取。显式使用多态 mapper 时，输出可能包含类型属性，反序列化子类型受白名单限制。
- `ObjectMapperCreator.getInstance()` 会懒创建并缓存实例；`newInstance()` 直接使用内部的 `instance` 字段，若在首次 `getInstance()` 之前调用会因 `instance` 为 `null` 而失败。应先调用 `getInstance()`，或确认该 Bean 已初始化过。
- `JsonTypeWhiteListLoader` 在 `afterSingletonsInstantiated` 阶段才把文件内容写入内部集合；在此之前调用 `contains` 会返回 `false`。加载失败会抛出 `RuntimeException`，阻止应用启动。
- 白名单采用“精确或前缀”两种匹配，例如 `java.util.` 会放行所有以该字符串开头的类；这对默认多态反序列化是安全边界，生产环境应审慎维护，避免使用过宽的前缀。
- `JacksonUtils` 是全局静态单例，自动配置会替换其 `objectMapper`；应用应避免在容器就绪前使用 `JacksonUtils.instance`。底层 `ObjectMapper` 配置完成后线程安全，但业务若重新配置共享 mapper，需自行保证并发安全。
- `GsonUtils` 不参与自动配置，也不使用 `ToolkitSimpleModule`；Gson 路径下 `Long` 不会自动变成字符串，两套工具的行为需要按场景区分。
- 扩展点：可提供自定义 `ObjectMapper`（在 Spring Boot 中定制 Jackson）、实现自己的 `Module`，或在排除本模块自动配置后自行创建 `ObjectMapperCreator` 并配置更严格的 `PolymorphicTypeValidator`。

## 相关文档

暂无。
