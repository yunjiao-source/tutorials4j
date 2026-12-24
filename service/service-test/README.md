# 鉴权与测试微服务

> 以真实调用验证认证事件、跨服务 HTTP 接口与对象存储链路的联调示例服务（artifactId: `service-test`），默认端口 9899。

## 模块简介

`service-test` 是 `service` 聚合下的可执行 Spring Boot 服务，源码只有启动类、两个组件和一个测试控制器，没有实体、仓储或业务服务。它通过 `assembly-resource-service-starter` 获得 Web、Sa-Token、缓存、OpenAPI、Nacos、Actuator、Prometheus、Brave 与 OpenFeign 能力，通过 `assembly-bus-amqp-starter` 获得 Spring Cloud Bus 与 RabbitMQ；再引入 `feature-bus-event`、`feature-upms-api`、`feature-basic-api`、`feature-oss-api` 作为事件与远程接口契约。自身配置仅端口、应用名、Nacos 配置导入与服务发现，远程调用目标由 Nacos 公共配置提供。

## 核心功能

- 启动与调度：`TestServiceApplication` 标注 `@SpringBootApplication` 与 `@EnableScheduling`，组件扫描根为 `tutorials4j.service.test`。
- 认证事件监听：`Test1Component` 用 `@EventListener` 接收总线投递的 `AuthRemoteEvent`，经 `JacksonUtils` 把 `data` 反序列化为 `AuthEvent` 后输出状态与事件内容。
- 定时探测用户接口：`Test2Component` 启动 5 秒后每 5 秒调用 `UpmsApiClient.getByUsername("admin")`，约 40% 概率改用不存在的 `admin1` 以覆盖失败分支，结果打印到标准输出。
- 定时探测字典接口：启动 7 秒后每 7 秒调用 `BasicApiClient.getDictDataByCode("xingzqy", null)` 并打印字典列表。
- 客户端类型：上述客户端是 Spring HTTP Interface（`@HttpExchange`），由各 `feature-*-api` 的自动配置通过 `@ImportHttpServices` 注册；本模块源码没有 `@FeignClient` 或 `@EnableFeignClients`，对 OpenFeign 仅有启动器传递依赖。
- OSS 联调：`TestOssController` 以 `/oss` 为前缀提供 `POST /oss/upload`、`GET /oss/download/{id}`、`GET /oss/query/{id}`；分别调用 `OssApiClient.upload(...)`、`downloadFile(id, true)`（固定内联预览）与 `fileInfo(id)`，远端路径为 `/oss/upload/single`、`/oss/download/{id}`、`/oss/query/{id}`。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| [`TestServiceApplication`](src/main/java/tutorials4j/service/test/TestServiceApplication.java) | 启动类，`@EnableScheduling` 使 `@Scheduled` 生效 |
| [`Test1Component`](src/main/java/tutorials4j/service/test/component/Test1Component.java) | 监听 `AuthRemoteEvent`，反序列化并记录 `AuthEvent` |
| [`Test2Component`](src/main/java/tutorials4j/service/test/component/Test2Component.java) | 两个 `@Scheduled` 探测任务，分别调用 UPMS 与基础字典客户端 |
| [`TestOssController`](src/main/java/tutorials4j/service/test/controller/TestOssController.java) | 对象存储上传、下载、查询联调端点，上传固定读取 `classpath:files/demo.jpg` |
| [`application.yml`](src/main/resources/application.yml) | 端口、应用名、Nacos 配置导入与服务发现连接 |
| [`pom.xml`](pom.xml) | 依赖两个启动器与四个 feature 模块 |
| [`oss.http`](src/test/resources/oss.http) | 手工调用三个 OSS 端点的 HTTP Client 示例，主机 `http://localhost:9899/oss` |
| [`UpmsApiClient`](../../feature/feature-upms-api/src/main/java/tutorials4j/feature/upms/api/UpmsApiClient.java) / [`BasicApiClient`](../../feature/feature-basic-api/src/main/java/tutorials4j/feature/basic/api/BasicApiClient.java) / [`OssApiClient`](../../feature/feature-oss-api/src/main/java/tutorials4j/feature/oss/api/OssApiClient.java) | 跨服务接口契约（位于 feature 模块），本模块注入使用 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 本模块自有：无 | — | 没有 `@AutoConfiguration` 或配置类 |
| `ApiUpmsFeatureAutoConfiguration` | 依赖 `feature-upms-api` 且 imports 被加载 | 注册 `upms` 分组的 `UpmsApiClient` |
| `ApiBasicFeatureAutoConfiguration` | 依赖 `feature-basic-api` 且 imports 被加载 | 注册 `basic` 分组的 `BasicApiClient` |
| `ApiOssFeatureAutoConfiguration` | 依赖 `feature-oss-api` 且 imports 被加载 | 注册 `oss` 分组的 `OssApiClient` |
| `BusToolkitAutoConfiguration` | 依赖 `toolkit-bus`（经 AMQP 启动器引入） | 按 `spring.cloud.bus.base-packages` 扫描远程事件类型 |
| `WebmvcSaTokenSecurityToolkitAutoConfiguration` 等 toolkit 自动配置 | 资源启动器传递的 toolkit 在 classpath | Sa-Token 过滤器与拦截器、WebMVC 异常处理、缓存、OpenAPI 等 |

### 自动配置注册

- 本模块没有自有 `AutoConfiguration.imports` 或 `@AutoConfiguration`；`@SpringBootApplication` 只扫描 `tutorials4j.service.test`。
- `feature-upms-api`、`feature-basic-api`、`feature-oss-api` 通过各自的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册客户端自动配置，`toolkit-bus` 注册总线自动配置，其余由两个启动器及其传递 Starter 提供；`feature-bus-event` 只提供 `AuthRemoteEvent`，没有自己的自动配置。

### 覆盖与关闭

- 本模块没有自有开关或 `@ConditionalOnProperty`；可用 `spring.autoconfigure.exclude` 排除 `Api*FeatureAutoConfiguration`，但这会让对应客户端 Bean 缺失，导致 `Test2Component` 或 `TestOssController` 构造注入失败。
- `spring.cloud.bus.enabled=false` 可关闭总线广播；此时 `Test1Component` 只能收到同进程事件。
- 客户端地址通过 `spring.http.serviceclient.{upms,basic,oss}.base-url` 调整，当前仅在 Nacos `base.yaml` 中定义。
- `application.yml` 中 `security.yaml` 被注释，导入的 `base.yaml` 未设置 `filter.auth-strategies`；Sa-Token 过滤器没有显式鉴权策略，部署前应按需恢复或配置，不要假定接口已受保护。
- 本模块代码不访问数据库，但 `feature-*-api` 传递引入 `spring-boot-starter-data-jpa` 与 MySQL 驱动，且导入了 `datasource.yaml`、`jpa.yaml`；不准备 MySQL 时应排除数据源/JPA 自动配置或裁剪依赖。

## 配置项

本模块没有自有 `@ConfigurationProperties` 或 `@Value`。下表为 [application.yml](src/main/resources/application.yml) 与所导入 Nacos 配置中的关键项，均由 Spring Boot、Spring Cloud 或第三方提供。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9899` | HTTP 监听端口 |
| `server.shutdown` | string | `graceful` | 优雅关闭 |
| `spring.application.name` | string | `service-test` | 应用名与 Nacos 服务名 |
| `spring.config.import` | list | 见 [application.yml](src/main/resources/application.yml) | 导入 `common` 组的 `environment`、`base`、`management`、`logger`、`datasource`、`jpa`、`redis`、`mq`、`cache`，以及 `service` 组的 `service-test.yaml`；`security.yaml` 被注释 |
| `spring.cloud.nacos.discovery.server-addr` | string | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` | Nacos 地址 |
| `spring.cloud.nacos.discovery.namespace` | string | `${TUTORIALS4J_NACOS_NAMESPACE:public}` | Nacos 命名空间 |
| `spring.cloud.nacos.discovery.group` | string | `DEFAULT_GROUP` | 服务发现分组 |
| `spring.cloud.nacos.discovery.username` / `password` | string | `nacos` / `nacos` | Nacos 认证信息 |
| `spring.http.serviceclient.upms.base-url` | string | 无（来自 Nacos `base.yaml`，示例 `lb://service-uaa`） | 用户接口分组地址 |
| `spring.http.serviceclient.basic.base-url` | string | 无（同一来源，示例 `lb://service-system`） | 字典接口分组地址 |
| `spring.http.serviceclient.oss.base-url` | string | 无（同一来源，示例 `lb://service-oss`） | 对象存储接口分组地址 |
| `spring.cloud.bus.*`、`spring.rabbitmq.*` | — | 由 Nacos `base.yaml` / `mq.yaml` 提供 | 总线 ID、全局扫描包 `tutorials4j.**.event.remote` 与 RabbitMQ 连接 |
| `spring.datasource.*`、`spring.jpa.*`、`spring.data.redis.*` | — | 由 Nacos 的 datasource/jpa/redis 配置提供 | 数据源、JPA 与 Redis 连接（Spring Boot / Spring Data） |

本地 YAML 只配置了 `spring.cloud.nacos.discovery.*`，没有 `spring.cloud.nacos.config.*`；Nacos 配置导入的连接参数依赖 Spring Cloud Alibaba 默认值或部署环境覆盖，需按实际部署核对。

## 快速开始

### 启动方式与前置条件

工程基线为 JDK 21、Spring Boot 4.2.0、Spring Cloud 2026.0.0。需准备可用的 Nacos 及上述配置（至少 `base.yaml` 提供调用地址与总线参数、`environment.yaml` 提供 `env.*` 占位值），Redis、RabbitMQ 可连接；要让定时任务和 OSS 接口成功，还需 `service-uaa`、`service-system`、`service-oss` 已注册到 Nacos；调用 `POST /oss/upload` 前需提供 classpath 资源 `files/demo.jpg`。构建后启动：

```bash
./mvnw -pl service/service-test -am spring-boot:run
```

Windows 使用 `mvnw.cmd`。本机直连地址为 `http://localhost:9899/oss/...`；经仓库示例网关访问为 `http://localhost:9801/api/test/oss/...`。

### 最简配置

以下为最小可用片段，完整导入列表见 [application.yml](src/main/resources/application.yml)；`base.yaml` 至少需提供三个 `spring.http.serviceclient.*.base-url` 与 `spring.cloud.bus.base-packages`。

```yaml
server:
  port: 9899
  shutdown: graceful
spring:
  application:
    name: service-test
  config:
    import:
      - optional:nacos:base.yaml?group=common
      - optional:nacos:service-test.yaml?group=service
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
```

## 依赖关系

- 工程内依赖：`assembly-resource-service-starter`、`assembly-bus-amqp-starter`、`feature-bus-event`、`feature-upms-api`、`feature-basic-api`、`feature-oss-api`。
- 传递能力：`toolkit-bus`（`BaseRemoteEvent` 与远程事件扫描）、`toolkit-http-service`（HTTP Service 分组与请求头拦截）、`feature-*-entity`（`UserVO`、`DictDataVO`、`FileInfo` 等模型及 JPA/MySQL 依赖）。
- 调用关系：`service-test` → `lb://service-uaa`（用户）、`lb://service-system`（字典）、`lb://service-oss`（文件）；RabbitMQ → Spring Cloud Bus → `Test1Component`；`service-gateway` → `lb://service-test`。

## 注意事项与扩展

- 上传接口固定加载 `files/demo.jpg`，本模块 `src/main/resources` 没有该文件（仓库内仅 `service-oss` 的测试资源存在 `demo.jpg`）；不补充资源时 `POST /oss/upload` 会失败。
- 两个定时任务是单实例本地调度，多实例部署会各自执行，没有分布式锁；硬编码用户名 `admin`/`admin1`、字典编码 `xingzqy` 与 5 秒/7 秒周期仅用于联调探测，结果用 `System.out` 输出，未做异常处理。
- 仓库 `docs/nacos` 下没有 `service-test.yaml`，导入项均为 `optional:`；缺失不会阻断导入，但 `base.yaml` 若缺少客户端地址或总线配置，跨服务调用与事件接收将不可用。
- `Test1Component` 只打印事件，没有消费幂等、落库或失败重试；复用到生产需补充消费侧处理。
- OSS 链路依赖 `service-oss` 的数据库与存储平台；本模块只发起调用，不保存文件元数据。

## 相关文档

- [084-消息模块-深入 Spring Cloud Stream 配置——Kafka、RabbitMQ、NATS 横向对比](../../docs/blog/084.md)
- [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](../../docs/blog/087.md)
