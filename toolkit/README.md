# Toolkit 工具模块

> 可复用、可插拔的 Spring Boot 基础设施层，覆盖核心工具、Web、缓存、数据访问、安全、消息、调度与对象存储等通用能力。

## 模块定位

`toolkit` 是 `tutorials4j` 的**技术能力层**，只沉淀与具体业务无关的通用组件，供 `feature` 功能模块、`assembly` 启动器与 `service` 微服务复用。各子模块遵循同一套约定：

- 基于 Spring Boot 自动配置，通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册；
- 配置属性统一使用 `tutorials4j.toolkit.*` 前缀（根前缀常量见 `PropertyConsts`）；
- 普遍使用 `@ConditionalOnMissingBean` 留出覆盖入口，业务方可以声明自己的 Bean 接管装配；
- 按需引入：每个子模块尽量只依赖其真正需要的第三方库，不使用“大而全”的聚合依赖。

## 模块清单

### 核心与 Web

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| toolkit-core | 线程池封装、统一异常与错误码、Snowflake ID、Spring/Bean 工具、SpEL 求值、枚举与通用模型 | [README](./toolkit-core/README.md) |
| toolkit-json | Jackson/Gson 封装、`ObjectMapper` 创建器、跨服务 JSON 安全类型白名单 | [README](./toolkit-json/README.md) |
| toolkit-webmvc | Spring MVC 全局异常处理、请求头与 Web 工具 | [README](./toolkit-webmvc/README.md) |
| toolkit-webflux | Spring WebFlux 全局异常处理 | [README](./toolkit-webflux/README.md) |
| toolkit-springdoc | Springdoc OpenAPI 文档自动配置 | [README](./toolkit-springdoc/README.md) |
| toolkit-p6spy | P6Spy SQL 日志格式化策略 | [README](./toolkit-p6spy/README.md) |
| toolkit-aop | AOP 依赖聚合（AspectJ、Resilience4j），无自有 Java 源码 | [README](./toolkit-aop/README.md) |
| toolkit-http-service | Spring HTTP Service 调用链路的请求头透传 | [README](./toolkit-http-service/README.md) |

### 缓存与分布式锁

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| toolkit-cache | 缓存抽象与模板、`CacheManager` 创建器、按缓存类型条件装配 | [README](./toolkit-cache/README.md) |
| toolkit-cache-caffeine | Caffeine 本地缓存管理器与命名缓存配置 | [README](./toolkit-cache-caffeine/README.md) |
| toolkit-cache-redis | Redis 缓存管理器、命名缓存、Lua 脚本执行与基于 Redis 的分布式锁 | [README](./toolkit-cache-redis/README.md) |
| toolkit-redisson | Redisson 可重入锁/阻塞锁及注解切面 | [README](./toolkit-redisson/README.md) |

### 数据访问

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| toolkit-data | 数据层通用实体/VO 抽象、JPA 属性转换器与数据错误码 | [README](./toolkit-data/README.md) |
| toolkit-data-hibernate | Hibernate 基础实体/Repository/Service、Snowflake 主键生成器 | [README](./toolkit-data-hibernate/README.md) |
| toolkit-data-mybatis-plus | MyBatis-Plus 拦截器、分页/防全表更新/乐观锁、审计字段与主键策略 | [README](./toolkit-data-mybatis-plus/README.md) |

### 安全、消息与调度

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| toolkit-sa-token | Sa-Token 安全配置、认证过滤器链、策略函数与 OAuth2 错误处理 | [README](./toolkit-sa-token/README.md) |
| toolkit-ip2region | 离线 IP 归属地查询与缓存策略 | [README](./toolkit-ip2region/README.md) |
| toolkit-bus | Spring Cloud Bus 远程事件基类 | [README](./toolkit-bus/README.md) |
| toolkit-xxl-job | XXL-Job 执行器自动配置与 `XxlJobSpringExecutor` 定制 | [README](./toolkit-xxl-job/README.md) |
| toolkit-oss | 对象存储（x-file-storage）封装、厂商配置与监控切面 | [README](./toolkit-oss/README.md) |

## 配置前缀总览

| 前缀 | 所属模块 | 文档 |
| --- | --- | --- |
| `tutorials4j.toolkit` | toolkit-core（线程池等） | [toolkit-core](./toolkit-core/README.md) |
| `tutorials4j.toolkit.cache` | toolkit-cache | [toolkit-cache](./toolkit-cache/README.md) |
| `tutorials4j.toolkit.cache.caffeine` | toolkit-cache-caffeine | [toolkit-cache-caffeine](./toolkit-cache-caffeine/README.md) |
| `tutorials4j.toolkit.cache.redis` | toolkit-cache-redis | [toolkit-cache-redis](./toolkit-cache-redis/README.md) |
| `tutorials4j.toolkit.data.mybatis-plus` | toolkit-data-mybatis-plus | [toolkit-data-mybatis-plus](./toolkit-data-mybatis-plus/README.md) |
| `tutorials4j.toolkit.security.sa-token` | toolkit-sa-token | [toolkit-sa-token](./toolkit-sa-token/README.md) |
| `tutorials4j.toolkit.ip2region` | toolkit-ip2region | [toolkit-ip2region](./toolkit-ip2region/README.md) |
| `tutorials4j.toolkit.xxl-job` | toolkit-xxl-job | [toolkit-xxl-job](./toolkit-xxl-job/README.md) |
| `tutorials4j.toolkit.oss` | toolkit-oss | [toolkit-oss](./toolkit-oss/README.md) |

> 具体配置键、默认值与生效条件以各子模块 README 和源码中的 `@ConfigurationProperties` 为准。

## 模块依赖关系

```text
toolkit-core
├── toolkit-json / toolkit-webmvc / toolkit-webflux / toolkit-aop
├── toolkit-cache ──> toolkit-cache-caffeine / toolkit-cache-redis
├── toolkit-data ──> toolkit-data-hibernate / toolkit-data-mybatis-plus
├── toolkit-sa-token
├── toolkit-ip2region
├── toolkit-bus ──> (feature-bus-event)
├── toolkit-xxl-job
├── toolkit-http-service
├── toolkit-oss
└── toolkit-springdoc / toolkit-p6spy
```

## 使用约定

1. 在业务模块中按需添加 `yunjiao-source.tutorials4j.toolkit` 下的依赖，版本由父工程 `${revision}` 统一管理；
2. 需要替换默认实现时，在业务代码中声明同类型 Bean，自动配置类的 `@ConditionalOnMissingBean` 会退让；
3. 需要关闭某个自动配置时，可使用对应的 `@ConditionalOnProperty` 开关；没有开关的模块请通过排除自动配置类的方式处理；
4. 所有自动配置类的清单、生效条件和装配内容见各子模块 README 的“自动配置”章节。
