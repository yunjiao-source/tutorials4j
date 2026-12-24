# 工具箱 AOP 聚合模块（toolkit-aop）

> `yunjiao-source.tutorials4j.toolkit:toolkit-aop`：依赖聚合模块，只通过 POM 引入 Spring Boot AspectJ 与 Resilience4j 能力，不包含自有 Java 源码、自动配置或配置项。

## 模块简介

toolkit-aop 是一个纯粹的 Maven 依赖聚合模块。仓库中该目录只有 `pom.xml`（以及构建产物），没有 `src/main/java`、`src/main/resources`，也没有任何类、接口或自动配置注册文件。

它存在的目的是把“切面编程 + 韧性治理”所需的依赖收敛为一个模块：引入 `spring-boot-starter-aspectj` 获得 Spring AOP/AspectJ 的代理与切面能力，引入 `resilience4j-spring-boot4` 获得 Resilience4j 的 Spring Boot 4 集成能力。业务工程如果既需要写 `@Aspect`，又需要在方法或服务上使用 Resilience4j 能力，可以直接依赖 toolkit-aop。

模块在依赖链中处于中间层：它依赖 toolkit-core；工程内 toolkit-cache-redis、toolkit-redisson、toolkit-http-service 等模块依赖它。这些下游模块再通过它获得 AOP 能力，而不必各自重复声明 AspectJ/AOP 依赖。

## 核心功能

本模块自身没有可描述的功能实现，以下能力均来自其声明的第三方依赖：

- `spring-boot-starter-aspectj`：引入 Spring AOP 与 AspectJ Weaver，使 Spring Boot 的 AOP 自动代理可用，业务可以定义 `@Aspect` 切面、使用 `@Around` 等通知拦截 Spring Bean 方法。
- `resilience4j-spring-boot4`：引入 Resilience4j 的 Spring Boot 4 集成，提供熔断、限流、舱壁隔离、重试、超时等韧性能力的自动配置与注解支持（具体传递模块与版本以该 starter 为准）。
- 间接提供 `toolkit-core`，使下游模块可以继续复用统一异常、SpEL、线程池等核心能力。
- 不提供自己的切面、注解、拦截器与配置属性；依赖引入后不会由本模块单独注册任何 Bean。
- 提供统一的依赖版本入口：AspectJ、Spring AOP 由 Spring Boot BOM 管理，Resilience4j 使用根 POM 中的 `resilience4j.version`（2.4.0）。

因此，引用本模块后能做什么，取决于业务代码如何使用 Spring AOP 与 Resilience4j；本模块不约定切点、优先级或韧性策略。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `toolkit-aop/pom.xml` | 模块唯一的源文件，声明父模块与三项依赖 |
| 无 `src/main/java` | 没有 Java 类、接口或注解 |
| 无 `src/main/resources` | 没有自动配置注册文件、属性文件或静态资源 |
| 引入的 Spring AOP / AspectJ | 由 `spring-boot-starter-aspectj` 提供 |
| 引入的 Resilience4j | 由 `resilience4j-spring-boot4` 提供 |
| 传递的 toolkit-core | 提供 core 的统一异常、SpEL、线程池等基础设施 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 无 | 不适用 | 本模块没有任何自动配置类；没有 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` |

### 自动配置注册

本模块没有自动配置注册文件。引入依赖后，Spring Boot 的 AOP 自动代理与 Resilience4j 的相关自动配置由第三方依赖自身提供；本模块不对它们的注册、条件或顺序施加额外控制。

### 覆盖与关闭

本模块没有 Bean，因此不存在 `@ConditionalOnMissingBean` 或 `@ConditionalOnProperty` 形式的覆盖与开关。第三方能力的开关遵循其自身约定，例如 Spring Boot 的 AOP 自动代理可通过标准属性控制（来源：Spring Boot，如 `spring.aop.auto`）；Resilience4j 的装配与配置遵循 `resilience4j-spring-boot4` 的约定（来源：Resilience4j）。本模块不提供额外的 `enabled` 开关。

## 配置项

本模块没有 `@ConfigurationProperties` 或 `@Value`，没有自有配置项。

引入的第三方依赖涉及以下标准配置来源，但不是本模块定义的属性：

- Spring Boot AOP 自动代理：`spring.aop.*`（来源：Spring Boot）。
- Resilience4j 的 Spring Boot 配置：`resilience4j.*`（来源：`resilience4j-spring-boot4`/Resilience4j）。

具体键、默认值与生效条件以对应第三方版本为准；本模块没有对它们做任何封装或重命名。

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-aop</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

本模块不需要任何 YAML 配置，引入依赖即可。Spring Boot 会根据 classpath 自动启用 AOP 自动代理；是否实际织入切面取决于业务是否声明了被 Spring 管理的 `@Aspect` Bean。若使用 Resilience4j 注解或自定义实例参数，请按 Resilience4j 的第三方配置约定在应用中配置 `resilience4j.*`，本模块不定义额外键。

## 依赖关系

- 本工程模块：`toolkit-core`。
- 关键第三方库：`io.github.resilience4j:resilience4j-spring-boot4`（2.4.0）、`org.springframework.boot:spring-boot-starter-aspectj`。
- 下游模块：`toolkit-cache-redis`、`toolkit-redisson`、`toolkit-http-service` 直接依赖本模块。

## 注意事项与扩展

- 本模块是聚合依赖，不是功能实现；不要在本模块中寻找切面类、注解或自动配置源码。需要了解具体能力，请直接查看 Spring AOP/AspectJ 与 Resilience4j 的官方文档。
- 由于依赖 toolkit-core，引入本模块也会把 `ToolkitAutoConfiguration` 带入 classpath；该自动配置需要 `Tracer` Bean。若下游只想使用 AOP 与 Resilience4j，则仍应按需排除不想要的核心自动配置。
- Spring AOP 基于代理实现（starter 默认方式），同类内部自调用不会经过代理；需要织入的方法必须是 Spring 容器管理的 Bean，并由外部调用。切面的执行顺序由 Spring AOP 的 `Ordered`/`@Order` 规则决定，本模块不预设顺序。
- 引入该聚合模块会同时带来 AspectJ 与 Resilience4j 依赖；如果项目只需要其中一种能力，直接声明对应第三方依赖可以避免无关传递依赖。若只需要 core 的异常/工具能力，则不应引入本模块。
- 扩展方式：在业务模块声明 `@Aspect` Bean 并按需注册切点； Resilience4j 的注解、实例配置及降级/限流策略由使用者定义。本模块不限制切面数量与顺序，也不提供统一封装。

## 相关文档

以下文章展示工程内基于 Spring AOP 的切面实现，可作为使用本依赖聚合模块的落地示例：

- [035-缓存模块-Redisson 分布式锁实战：可重入锁与阻塞锁的设计与实现](../../docs/blog/035.md)
- [036-缓存模块-基于 Redis 自定义缓存锁的设计与实现](../../docs/blog/036.md)
- [037-缓存模块-基于 Guava Striped 的声明式本地锁设计与实现](../../docs/blog/037.md)
- [081-缓存模块-基于 Redis + AOP 的幂等性守卫设计与实现](../../docs/blog/081.md)
