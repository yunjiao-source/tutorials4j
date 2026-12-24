# Springdoc 文档工具包

> 为 Springdoc OpenAPI 提供默认文档元信息与外部文档地址的文档工具包（`toolkit-springdoc`）。

## 模块简介

本模块在引入 `springdoc-openapi-starter-webmvc-ui` 的基础上，自动注册一个带项目元信息的 `OpenAPI` Bean：标题、版本、许可证、外部文档，以及根据 `spring.application.name` 拼接的服务描述。当业务方自定义了 `OpenAPI` Bean 时，自动配置退让，不覆盖用户的完整文档定义。

模块位于 `toolkit` 聚合下，依赖 `toolkit-core` 与 `springdoc-openapi-starter-webmvc-ui`。它面向 Servlet Web 应用，使用 Springdoc 的 WebMVC UI 启动器；文档端点与 Swagger UI 由 Springdoc 自身提供。

适用场景：需要统一的默认 OpenAPI 基本信息；希望把 `spring.application.name` 体现在接口文档描述中；希望保留自定义 `OpenAPI` 能力而不被自动配置覆盖。

## 核心功能

- 注册默认 `OpenAPI` Bean（Bean 名 `toolkitOpenAPI`），标题为“接口文档”。
- 版本固定为 `Swagger V3`。
- 描述由 `${spring.application.name:}` 拼接为“`<应用名>`的应用服务文档”，未配置应用名时为空串开头的描述。
- 许可证为 `MIT License`，链接为 `https://mit-license.org/`。
- 外部文档指向 `Tutorials For Java`，地址为仓库 Gitee 主页。
- 用户自定义 `OpenAPI` Bean 时自动退让（`@ConditionalOnMissingBean`）。
- 提供 Springdoc WebMVC UI 依赖，具备接口文档与 Swagger UI 的运行能力。
- 自动配置类同时实现 `WebMvcConfigurer`（当前没有覆盖任何配置方法），可被 Spring MVC 识别为配置 Bean。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.springdoc.autoconfigure.SpringdocToolkitAutoConfiguration` | 自动配置类，创建默认 `OpenAPI` Bean |
| `src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 自动配置注册清单 |
| `src/test/java/.../SpringdocToolkitAutoConfigurationTest` | 覆盖 Bean 注册、描述拼接、自定义 Bean 退让、imports 登记等测试 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `SpringdocToolkitAutoConfiguration` | 无 `@ConditionalOn*` 条件（`@AutoConfiguration`） | 通过 `@Value("${spring.application.name:}")` 读取应用名；`@Bean @ConditionalOnMissingBean` 注册 `OpenAPI` |

### 自动配置注册

`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册 `SpringdocToolkitAutoConfiguration`，引入本模块后自动生效。

### 覆盖与关闭

- 唯一的自动退让条件是 `OpenAPI` Bean 上的 `@ConditionalOnMissingBean`；声明任意 `OpenAPI` Bean 后本模块不再注册默认 Bean。
- 本模块没有自有开关属性，也没有 `@ConditionalOnProperty`。`springdoc.*` 属于 Springdoc 库自身配置，不会阻止本模块创建 `OpenAPI` Bean（例如 `springdoc.api-docs.enabled=false` 只影响文档端点）。
- 完全关闭本模块可使用 `spring.autoconfigure.exclude` 排除 `SpringdocToolkitAutoConfiguration`。
- 自定义 Bean 的做法：提供 `@Bean OpenAPI customOpenAPI()`，自动配置会检测到同类型 Bean 并退让。

## 配置项

本模块没有 `@ConfigurationProperties`，仅有 `@Value` 读取项。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `spring.application.name` | `String` | 空串 | 拼接 OpenAPI 描述“的应用服务文档”前缀 |

Springdoc 自身的 `springdoc.*`、Swagger UI 路径等配置由 `springdoc-openapi-starter-webmvc-ui` 处理，不在本模块定义。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-springdoc</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
spring:
  application:
    name: service-demo
```

启动后即可通过 Springdoc 默认端点访问 OpenAPI 文档与 Swagger UI；本模块仅补充文档元信息，不改变 Springdoc 的默认路径。

## 依赖关系

| 依赖 | 作用 |
| --- | --- |
| `toolkit-core` | 工程内核心依赖，供模块统一管理 |
| `springdoc-openapi-starter-webmvc-ui` | OpenAPI 模型、WebMVC 集成与 Swagger UI |
| `io.swagger.core.v3:swagger-models`（传递） | `OpenAPI`、`Info`、`License`、`ExternalDocumentation` 模型 |

## 注意事项与扩展

- 默认 `OpenAPI` 只提供文档元信息，不包含分组、鉴权方案、服务器地址等；这些需要通过自定义 `OpenAPI` Bean 补充。
- 自定义 `OpenAPI` Bean 后，本模块的标题、描述、许可证与外部文档全部不生效，需要自行设置。
- `spring.application.name` 未配置时描述为“的应用服务文档”，建议显式配置应用名。
- 本模块依赖的是 WebMVC UI 启动器，面向 Servlet 应用；响应式应用不应直接引入该依赖。
- 自动配置实现 `WebMvcConfigurer` 但没有重写方法，不要依赖它完成额外的 MVC 配置。
- 测试类验证了自定义 `OpenAPI` Bean 时自动配置退让，可作为扩展时的参考。

## 相关文档

- [030-Web模块-Spring Boot 验证与 OpenAPI 集成实战：从校验规则到文档生成](../../docs/blog/030.md)
