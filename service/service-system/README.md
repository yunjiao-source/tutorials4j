# 系统微服务

> 承载基础功能 Web 能力的可执行微服务（artifactId: `service-system`），默认端口 9803，提供字典、配置与公司等系统管理接口。

## 模块简介

`service-system` 是一个以装配为主的系统微服务：自身只包含启动类和一个 JPA 扫描配置，没有自有控制器或业务服务。它通过依赖 `feature-basic-web` 暴露基础功能接口，通过 `assembly-resource-service-starter` 获得 Servlet Web、Sa-Token、缓存、监控、链路追踪、Nacos 与 OpenFeign 等基础设施，通过 `assembly-bus-amqp-starter` 接入 Spring Cloud Bus。

接口内容由 `feature-basic-web` 与 `feature-basic-service` 提供，主要覆盖字典类型、字典数据、系统配置和公司信息。`SystemServiceConfiguration` 把基础功能的实体与仓库纳入当前服务，使这些能力可以直接连接数据库运行。

适用于集中部署系统管理类接口的场景。仓库示例网关将 `/api/system/**` 路由到 `lb://service-system` 并执行 `StripPrefix=2`，因此服务内部接口路径以 `/basic/...` 开头，外部通常通过 `/api/system/basic/...` 访问。

## 核心功能

- 暴露 `feature-basic-web` 提供的四组接口：`/basic/dict-type`、`/basic/dict-data`、`/basic/configs`、`/basic/companies`。
- 字典能力包含字典类型与字典数据的增删改查、根节点/子节点查询、树形查询、按编码查询、全量映射与版本号查询。
- 配置与公司能力由基础功能模块提供，支持分页、按编码/分类/组织编码查询等操作。
- `feature-basic-service` 的自动配置开启缓存并扫描服务组件；字典数据等缓存名在公共 Nacos 缓存配置中定义。
- `SystemServiceConfiguration` 通过 `@EntityScan` 与 `@EnableJpaRepositories` 接入基础实体与仓库，仓库基类使用 `QueryRepositoryImpl`。
- 基础设施由资源服务启动器提供：Spring MVC、Sa-Token、Caffeine/Redis 缓存、Actuator、Prometheus、Brave 追踪、Nacos Discovery/Config 与 OpenFeign。
- 通过 AMQP 启动器接入 Spring Cloud Bus；`application.yml` 导入 `mq.yaml`，RabbitMQ 是运行时依赖。
- 服务启用优雅关闭（`server.shutdown: graceful`），并注册到 Nacos。
- 启动类未声明事务、排程或自定义 Web 配置，行为由依赖模块与 Nacos 配置决定。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`SystemServiceApplication`](src/main/java/tutorials4j/service/system/SystemServiceApplication.java) | 启动类，`@SpringBootApplication` |
| [`SystemServiceConfiguration`](src/main/java/tutorials4j/service/system/config/SystemServiceConfiguration.java) | 扫描基础实体与仓库，仓库基类为 `QueryRepositoryImpl` |
| [`application.yml`](src/main/resources/application.yml) | 端口、应用名、Nacos 配置导入与服务发现配置 |
| [`pom.xml`](pom.xml) | 依赖 `feature-basic-web`、资源服务启动器与 AMQP 启动器 |
| [`WebBasicFeatureAutoConfiguration`](../../feature/feature-basic-web/src/main/java/tutorials4j/feature/basic/autoconfigure/WebBasicFeatureAutoConfiguration.java) | 依赖模块自动配置，扫描基础 Web 控制器 |
| [`ServiceBasicFeatureAutoConfiguration`](../../feature/feature-basic-service/src/main/java/tutorials4j/feature/basic/autoconfigure/ServiceBasicFeatureAutoConfiguration.java) | 依赖模块自动配置，开启缓存并扫描基础服务 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 本模块自有：无 | - | 本模块没有 `@AutoConfiguration` 类，启动时只扫描 `tutorials4j.service.system` |
| `WebBasicFeatureAutoConfiguration` | 依赖 `feature-basic-web` 且自动配置加载 | 扫描 `tutorials4j.feature.basic.controller`，注册基础 Web 控制器 |
| `ServiceBasicFeatureAutoConfiguration` | 依赖 `feature-basic-service` 且自动配置加载 | 开启缓存，扫描 `tutorials4j.feature.basic.service` |
| `WebmvcSaTokenSecurityToolkitAutoConfiguration` | classpath 存在 `SaServletFilter` 且为 Servlet Web 应用 | 注册 Sa-Token Servlet 过滤器、安全上下文过滤器与拦截器 |

### 自动配置注册

- 本模块没有自有的 `AutoConfiguration.imports`；启动类通过 `@SpringBootApplication` 扫描 `tutorials4j.service.system`。
- 基础功能的自动配置由依赖模块的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册。
- 本模块的 `SystemServiceConfiguration` 是普通配置类，由启动类组件扫描加载。
- 资源服务启动器与 AMQP 启动器通过各自的自动配置引入 Sa-Token、缓存、Actuator、Nacos 与总线能力。

### 覆盖与关闭

- 本模块没有自有开关或 `@ConditionalOnProperty`；可通过 `spring.autoconfigure.exclude` 排除依赖模块的自动配置。
- 实体与仓库扫描范围在 `SystemServiceConfiguration` 中硬编码为 `tutorials4j.feature.basic.entity` 与 `tutorials4j.feature.basic.repository`，调整范围需要修改该配置类。
- 安全策略、缓存、数据源、JPA、消息队列等行为由 Nacos 配置控制；本模块的 `service-system.yaml` 在仓库示例中为空文件。
- 若不需要基础 Web 能力，可以移除对 `feature-basic-web` 的依赖，但当前模块也将不再提供任何业务接口。

## 配置项

本模块没有自有的 `@ConfigurationProperties` 或 `@Value` 配置项。`application.yml` 与导入的 Nacos 公共配置包含以下关键项：

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9803` | HTTP 监听端口 |
| `server.shutdown` | string | `graceful` | 优雅关闭 |
| `spring.application.name` | string | `service-system` | 应用名与服务注册名 |
| `spring.config.import` | 列表 | 见源码 | 导入 Nacos 的公共配置（environment、base、management、logger、datasource、jpa、redis、mq、cache、security）及 `service-system.yaml` |
| `spring.cloud.nacos.discovery.server-addr` | string | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` | Nacos 地址 |
| `spring.cloud.nacos.discovery.namespace` | string | `${TUTORIALS4J_NACOS_NAMESPACE:public}` | Nacos 命名空间 |
| `spring.cloud.nacos.discovery.group` | string | `DEFAULT_GROUP` | 服务发现分组 |
| `spring.cloud.nacos.discovery.username` / `password` | string | `nacos` / `nacos` | Nacos 认证信息，可由环境变量覆盖 |
| `spring.datasource.*` | - | 由 Nacos 提供 | MySQL 数据源，第三方配置 |
| `spring.data.redis.*` | - | 由 Nacos 提供 | Redis 连接，Spring Data Redis 配置 |
| `spring.rabbitmq.*` | - | 由 Nacos 提供 | RabbitMQ 连接，Spring Boot 配置 |
| `tutorials4j.toolkit.security.sa-token.*` | - | 由 Nacos 提供 | 安全过滤器与拦截器策略，公共 `security.yaml` 示例启用 `logging`、`sameToken` 等 |
| `tutorials4j.toolkit.cache.*` | - | 由 Nacos 提供 | 缓存方案，示例使用 Redis |

## 快速开始

### 启动方式与最简配置

启动类：`tutorials4j.service.system.SystemServiceApplication`。本模块未定义 Profile，配置通过 `application.yml` 与 Nacos 导入。

```yaml
server:
  port: 9803
  shutdown: graceful
spring:
  application:
    name: service-system
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
```

完整配置见 [application.yml](src/main/resources/application.yml)。启动前需准备 Nacos（提供公共配置）、MySQL、Redis、RabbitMQ；公共配置中的 JPA 实体/建表策略需能创建或映射基础功能表。构建后可执行：

```bash
mvn -pl service/service-system -am spring-boot:run
```

## 依赖关系

- 工程内依赖：`feature-basic-web`、`assembly-resource-service-starter`、`assembly-bus-amqp-starter`。
- `feature-basic-web` 依赖 `feature-basic-service`，后者继续依赖基础实体与 Spring Data JPA 相关能力。
- 运行链路：外部请求经网关示例路由 `/api/system/**` 转发到 `lb://service-system`，`StripPrefix=2` 后落到 `/basic/...`。
- 缓存与安全由启动器中的 toolkit 模块提供；数据库与消息中间件由 Nacos 公共配置提供。

## 注意事项与扩展

- 本模块没有自有业务代码；接口路径与行为以 `feature-basic-web` 的控制器实现为准，修改接口应改 feature 模块而不是在服务中新增控制器。
- 仓库示例的 [service-system.yaml](../../docs/nacos/service-system.yaml) 为空，实际运行时依赖公共 Nacos 配置；缺少数据源/JPA 配置时服务无法正常连接基础数据。
- 公共 `security.yaml` 示例启用的鉴权策略为 `logging` 与 `sameToken`，`checkLogin` 被注释；对外访问控制主要由网关承担，具体以部署安全配置为准。
- 字典与配置查询存在缓存，`feature-basic-service` 开启 `@EnableCaching`；更新数据后如需即时生效，需要确认缓存失效或过期策略。
- 该服务没有自带定时任务、文件存储或消息生产者；新增能力应优先通过依赖对应 feature 模块或编写独立服务实现。
- 网关示例 `/api/system/**` 的 `StripPrefix=2` 假设外部路径以 `/api/system` 开头，直接访问服务时应使用 `/basic/...`。

## 相关文档

- [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](../../docs/blog/043.md)
