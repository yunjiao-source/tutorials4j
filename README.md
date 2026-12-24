# tutorials4j

> Java 教程工程：基于 Spring Boot 4 / Spring Cloud 的自研业务框架与微服务实践，**代码 + 模块文档 + 博客**一站式学习。

`tutorials4j`（Java 教程）是一个面向 **Java 21** 的多模块教学与实战工程：由 `toolkit`、`feature`、`assembly`、`service` 四个聚合工程共 45 个子模块组成，既有可复用、可扩展的基础设施代码（线程池、缓存、数据访问、多租户、安全认证、消息、调度、对象存储、AI 等能力域），也有可直接启动的微服务示例；每个模块都配有 `README.md` 说明功能、自动配置与配置项，每个核心组件还在 `docs/blog` 配有源码级技术文章、在 `docs/images` 配有演示截图，适合作为 Spring Boot 业务框架的设计参考与脚手架。

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 运行环境 | Java 21、Maven Wrapper |
| 基础框架 | Spring Boot 4.2.0、Spring Cloud 2026.0.0、Spring Cloud Alibaba 2025.1.0.0 |
| 微服务 | Nacos 服务发现与配置中心、Spring HTTP Interface（`@HttpExchange`）、OpenFeign 启动器、Spring Cloud Gateway、Spring Cloud Bus（AMQP/Kafka/NATS） |
| 安全认证 | Sa-Token 1.46.0（含 OAuth2、JWT）、RBAC |
| 数据访问 | Hibernate/JPA、MyBatis-Plus 3.5.15、MySQL、PostgreSQL、H2、P6Spy |
| 缓存与锁 | Spring Cache、Caffeine、Redis、Redisson 4.7.0 |
| 调度与消息 | XXL-Job 3.4.2、PowerJob 5.1.2、RabbitMQ、Kafka、NATS |
| 对象存储 | x-file-storage 2.3.0（内置 MinIO 依赖，其余厂商 SDK 由父工程统一管理版本、按需引入） |
| AI | Spring AI 2.1.0、Spring AI Alibaba、DashScope、OpenAI、DeepSeek、Ollama、Anthropic、MCP、RAG |
| 可观测性 | Actuator、Micrometer、Prometheus、Brave 链路追踪 |
| 接口文档 | Springdoc OpenAPI 3.1.1 |

## 仓库结构

```text
tutorials4j
├── toolkit/      # 技术能力层（20 个模块）：核心、Web、缓存、数据、安全、消息、调度、对象存储
├── feature/      # 业务功能层（15 个模块）：UPMS、Basic、OSS，按 entity/service/web/api/component 分层
├── assembly/     # 启动器聚合层（2 个模块）：按微服务场景组合依赖
├── service/      # 可执行微服务（8 个）：网关、认证、系统、AI、MCP、RAG、OSS、联调示例
├── docs/blog/    # 源码级技术文章
├── docs/nacos/   # Nacos 公共配置示例
├── docs/images/  # 演示截图
└── pom.xml       # 统一依赖管理与版本（${revision}）
```

## 模块导航

> 每个模块的功能、自动配置类、配置项、依赖关系与使用示例均见其 `README.md`。建议从对应目录的 README 开始阅读。

### Toolkit 工具模块

详细索引见 [toolkit/README.md](toolkit/README.md)。

| 模块 | 说明 |
| --- | --- |
| [toolkit-core](toolkit/toolkit-core/README.md) | 线程池封装、统一异常与错误码、Snowflake ID、Spring/Bean 工具、SpEL、通用模型 |
| [toolkit-json](toolkit/toolkit-json/README.md) | Jackson/Gson 封装、`ObjectMapper` 创建与 JSON 安全白名单 |
| [toolkit-webmvc](toolkit/toolkit-webmvc/README.md) | Spring MVC 全局异常处理与 Web 工具 |
| [toolkit-webflux](toolkit/toolkit-webflux/README.md) | Spring WebFlux 全局异常处理 |
| [toolkit-cache](toolkit/toolkit-cache/README.md) | 缓存抽象与模板、`CacheManager` 创建器、按缓存类型条件装配 |
| [toolkit-cache-caffeine](toolkit/toolkit-cache-caffeine/README.md) | Caffeine 本地缓存管理器与命名缓存 |
| [toolkit-cache-redis](toolkit/toolkit-cache-redis/README.md) | Redis 缓存管理器、命名缓存、Lua 脚本与基于 Redis 的分布式锁 |
| [toolkit-redisson](toolkit/toolkit-redisson/README.md) | Redisson 可重入锁/阻塞锁及切面 |
| [toolkit-data](toolkit/toolkit-data/README.md) | 数据层通用实体/VO 抽象、JPA 属性转换器与错误码 |
| [toolkit-data-hibernate](toolkit/toolkit-data-hibernate/README.md) | Hibernate 基础实体/Repository/Service 与 Snowflake 主键生成器 |
| [toolkit-data-mybatis-plus](toolkit/toolkit-data-mybatis-plus/README.md) | MyBatis-Plus 拦截器、分页/防全表更新/乐观锁、审计字段与主键策略 |
| [toolkit-p6spy](toolkit/toolkit-p6spy/README.md) | P6Spy SQL 日志格式化策略 |
| [toolkit-ip2region](toolkit/toolkit-ip2region/README.md) | 离线 IP 归属地查询与缓存策略 |
| [toolkit-sa-token](toolkit/toolkit-sa-token/README.md) | Sa-Token 安全配置、认证过滤器链、策略函数与 OAuth2 错误处理 |
| [toolkit-bus](toolkit/toolkit-bus/README.md) | Spring Cloud Bus 远程事件基类 |
| [toolkit-xxl-job](toolkit/toolkit-xxl-job/README.md) | XXL-Job 执行器自动配置与定制 |
| [toolkit-http-service](toolkit/toolkit-http-service/README.md) | Spring HTTP Service 调用链路的请求头透传 |
| [toolkit-aop](toolkit/toolkit-aop/README.md) | AOP 依赖聚合（AspectJ、Resilience4j） |
| [toolkit-springdoc](toolkit/toolkit-springdoc/README.md) | Springdoc OpenAPI 文档自动配置 |
| [toolkit-oss](toolkit/toolkit-oss/README.md) | x-file-storage 对象存储封装、厂商配置与监控切面 |

### Feature 功能模块

详细索引见 [feature/README.md](feature/README.md)。

| 模块 | 说明 |
| --- | --- |
| [feature-core](feature/feature-core/README.md) | 功能层公共配置、认证事件/状态与 HTTP 服务常量 |
| [feature-bus-event](feature/feature-bus-event/README.md) | 基于 Spring Cloud Bus 的认证相关远程事件 |
| [feature-upms-entity](feature/feature-upms-entity/README.md) | 用户、角色、权限、菜单、组织、客户端、OAuth2 身份、登录历史等实体 |
| [feature-upms-service](feature/feature-upms-service/README.md) | UPMS Repository 与业务服务 |
| [feature-upms-component](feature/feature-upms-component/README.md) | 认证组件、登录计数、事件监听与 XXL-Job 任务组件 |
| [feature-upms-api](feature/feature-upms-api/README.md) | UPMS 远程调用 HTTP Interface 客户端 |
| [feature-upms-web](feature/feature-upms-web/README.md) | UPMS 管理端 REST 控制器 |
| [feature-basic-entity](feature/feature-basic-entity/README.md) | 公司、配置、字典类型/字典数据等基础实体 |
| [feature-basic-service](feature/feature-basic-service/README.md) | 基础功能 Repository 与业务服务 |
| [feature-basic-api](feature/feature-basic-api/README.md) | 基础功能远程调用 HTTP Interface 客户端 |
| [feature-basic-web](feature/feature-basic-web/README.md) | 基础功能 REST 控制器 |
| [feature-oss-entity](feature/feature-oss-entity/README.md) | 文件与分片记录实体 |
| [feature-oss-service](feature/feature-oss-service/README.md) | 文件记录持久化、文件服务与 x-file-storage 转换 |
| [feature-oss-api](feature/feature-oss-api/README.md) | 对象存储远程调用 HTTP Interface 客户端 |
| [feature-oss-web](feature/feature-oss-web/README.md) | 上传、下载、查询控制器 |

### Assembly 启动器

详细索引见 [assembly/README.md](assembly/README.md)。

| 模块 | 说明 |
| --- | --- |
| [assembly-resource-service-starter](assembly/assembly-resource-service-starter/README.md) | 业务资源微服务启动器：Web、安全、缓存、OpenAPI、监控、Nacos、OpenFeign |
| [assembly-bus-amqp-starter](assembly/assembly-bus-amqp-starter/README.md) | Spring Cloud Bus + AMQP 消息总线启动器 |

### Service 微服务

详细索引见 [service/README.md](service/README.md)。

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| [service-gateway](service/service-gateway/README.md) | 9801 | 统一入口：路由转发、Sa-Token 鉴权、Sentinel 限流、请求头附加 |
| [service-uaa](service/service-uaa/README.md) | 9802 | 统一认证授权：Sa-Token OAuth2 登录授权与用户/权限接口 |
| [service-system](service/service-system/README.md) | 9803 | 系统管理：公司、配置、字典等基础功能接口 |
| [service-ai](service/service-ai/README.md) | 9804 | AI 对话与 Agent：多模型 ChatClient、会话记忆、工具调用、流式输出 |
| [service-ai-mcp](service/service-ai-mcp/README.md) | 9805 | MCP 服务端：把天气、工单等工具暴露为 MCP Tool |
| [service-ai-rag](service/service-ai-rag/README.md) | 9806 | RAG 检索增强：文档读取/切分、向量库、ES、Neo4j 图谱 |
| [service-oss](service/service-oss/README.md) | 9807 | 对象存储服务：文件上传、下载、查询与记录持久化 |
| [service-test](service/service-test/README.md) | 9899 | 联调示例服务：验证 HTTP Interface、Bus 事件、对象存储等跨服务能力 |

## 快速开始

### 环境要求

- JDK 21；
- 使用仓库自带的 Maven Wrapper（`./mvnw` / `mvnw.cmd`），无需单独安装 Maven；
- 完整启动微服务还需按需准备 MySQL、Redis、RabbitMQ、Nacos 等中间件；各服务默认连接本地 Nacos（`127.0.0.1:8848`），可通过 `TUTORIALS4J_NACOS_ADDR` 等环境变量覆盖。

### 构建

```bash
# Windows 使用 mvnw.cmd
./mvnw -v
./mvnw clean package

# 父工程默认 skipTests=true，需要执行测试时显式开启
./mvnw test -DskipTests=false
```

### 启动服务

```bash
# 启动单个服务（同时构建其依赖模块）
./mvnw -pl service/service-system -am spring-boot:run

# 只使用某个工具模块时，引入对应依赖即可
# yunjiao-source.tutorials4j.toolkit:toolkit-core:${revision}
```

各服务端口与所需中间件见上表及各服务 README。

## 自动配置与配置约定

- 工具/功能模块通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册自动配置，引入依赖后自动生效；
- 自动配置普遍使用 `@ConditionalOnMissingBean`，业务方声明同类型 Bean 即可覆盖默认实现；
- 配置属性以 `tutorials4j.*` 为根前缀，常用前缀如下：

| 配置前缀 | 模块 |
| --- | --- |
| `tutorials4j.toolkit` | toolkit-core |
| `tutorials4j.toolkit.cache` | toolkit-cache |
| `tutorials4j.toolkit.cache.caffeine` | toolkit-cache-caffeine |
| `tutorials4j.toolkit.cache.redis` | toolkit-cache-redis |
| `tutorials4j.toolkit.data.mybatis-plus` | toolkit-data-mybatis-plus |
| `tutorials4j.toolkit.security.sa-token` | toolkit-sa-token |
| `tutorials4j.toolkit.ip2region` | toolkit-ip2region |
| `tutorials4j.toolkit.xxl-job` | toolkit-xxl-job |
| `tutorials4j.toolkit.oss` | toolkit-oss |
| `tutorials4j.feature.upms` | feature-core |
| `tutorials4j.service.upms` | service-uaa（前缀已预留，当前属性类无字段） |
| `tutorials4j.service.ai` | service-ai |

- 配置键、默认值与生效条件以各模块 README 及其 `@ConfigurationProperties` 源码为准；配置前缀常量集中定义在 `toolkit-core` 的 `PropertyConsts` 中。

## 文档

- 模块文档：见上方模块导航，每个模块目录下的 `README.md`；
- 博客文章：见下方“博客文章”，源码位于 `docs/blog/`；
- Nacos 配置示例：`docs/nacos/`；
- 演示截图：`docs/images/`。

## 源代码

* 本项目其他源码仓库： [gitee](https://gitee.com/yunjiao-source/tutorials4j),[gitcode](https://gitcode.com/yun-jiao/tutorials4j),[github](https://github.com/yunjiao-source/tutorials4j)
* 前端代码源码仓库(基于vue-vben-admin-5.7.0)：[gitee](https://gitee.com/yunjiao-source/tutorials4j_vue),[gitcode](https://gitcode.com/yun-jiao/tutorials4j_vue),[github](https://github.com/yunjiao-source/tutorials4j_vue)

## 公众号

如果对我的项目代码感兴趣，请关注我的公众号，有很多文章等着你


![杨运交](qrcode_for_gh_31209a11b93e_258.jpg)


## 项目运行图

### vue前端
前端登录用户：admin/123456

> 登录界面
![登录界面](docs/images/001.jpg )

> 登录成功
![登录成功](docs/images/002.jpg )

### OAuth2统一登录

> 统一登录
![登录界面](docs/images/003.jpg )

> 登录授权
![登录界面](docs/images/004.jpg )

### service-uaa 微服务接口

> 客户端管理
![客户端管理](docs/images/005.jpg )

> 账户
![账户](docs/images/006.jpg )

> 组织管理
![组织管理](docs/images/007.jpg )

> 权限管理
![权限管理](docs/images/008.jpg )

> 角色管理
![角色管理](docs/images/009.jpg )

> OAUTH2
![OAUTH2](docs/images/010.jpg )

> 菜单管理
![菜单管理](docs/images/011.jpg )

> 认证历史
![认证历史](docs/images/012.jpg )

### service-system 微服务接口

> 系统配置
![系统配置](docs/images/013.jpg )

> 字典类型
![字典类型](docs/images/014.jpg )

> 字典数据
![字典数据](docs/images/015.jpg )

> 公司管理
![公司管理](docs/images/016.jpg )

### service-oss 微服务接口

> oss
![oss](docs/images/017.jpg )

## 博客文章

### 版本（v3.5.16）

* [004-缓存模块-Caffeine缓存自定义：构建灵活的Spring Boot缓存管理器](docs/blog/004.md)                                                                                  
* [005-缓存模块-Redis自定义缓存：基于Spring Boot的精细化缓存管理实践](docs/blog/005.md)                                                                                
* [006-缓存模块-两级缓存实战：基于 Caffeine + Redis 的多级缓存设计与实现](docs/blog/006.md)
* [007-租户模块-基于 TransmittableThreadLocal 与 TaskDecorator 的租户上下文传递设计](docs/blog/007.md)
* [008-租户模块-基于Caffeine的租户隔离与两级缓存实践](docs/blog/008.md)
* [009-租户模块-基于 Hibernate 的多租户连接提供者设计实战](docs/blog/009.md)
* [010-数据模块-多数据源管理器在 Hibernate 多租户中的应用](docs/blog/010.md)
* [011-数据模块-基于雪花算法的 Hibernate 分布式主键生成器设计与实现](docs/blog/011.md)
* [012-缓存模块-基于 Spring Cache 的缓存操作模版，支持Caffeine缓存, Redis缓存及两级缓存](docs/blog/012.md)
* [013-缓存模块-基于Redis的计数器缓存模板设计——AbstractCounterCacheTemplate 技术解析](docs/blog/013.md)
* [014-web模块-构建可重复读取的请求体：Spring Boot 请求缓存过滤器设计与实现](docs/blog/014.md)
* [015-web模块-基于Spring Boot的HTTP客户端日志与默认配置实战](docs/blog/015.md)
* [016-web模块-基于 MDC 的分布式追踪框架设计与实现](docs/blog/016.md)
* [017-web模块-基于计数器的接口幂等性与访问限流设计实战](docs/blog/017.md)
* [018-web模块-基于AntiSamy的XSS攻击防护过滤器设计与实现](docs/blog/018.md)
* [019-数据模块-MyBatis-Plus 拦截器扩展设计：基于函数式接口与 Spring 自动装配](docs/blog/019.md)
* [020-缓存模块-基于 BeanCreator 的缓存管理器创建器模式设计与实践](docs/blog/020.md)
* [021-数据模块-基于 BaseEnum 的统一枚举处理方案：序列化与 JPA 转换实践](docs/blog/021.md)
* [022-数据模块-基于雪花算法的 MyBatis-Plus 主键生成器设计与实现](docs/blog/022.md)
* [023-数据模块-深入剖析 MyBatis 通用枚举处理器：BaseEnum 与 BaseEnumTypeHandler 的设计与实现](docs/blog/023.md)
* [024-Web模块-基于 AntiSamy 的 Spring Boot XSS 防护实践：从过滤器到反序列化的多层防御](docs/blog/024.md)
* [025-Web模块-基于 Spring Boot 的请求日志过滤器设计与实现](docs/blog/025.md)
* [026-数据模块-基于 MyBatis Plus 的企业级数据访问框架设计与实现](docs/blog/026.md)
* [027-Web模块-基于 Spring MVC 的 API 签名校验拦截器设计与实现](docs/blog/027.md)
* [028-缓存模块-命名缓存：多级个性化缓存配置的设计与实现](docs/blog/028.md)
* [029-公共模块-基于 Jakarta Validation 实现的自定义日期时间格式校验](docs/blog/029.md)
* [030-Web模块-Spring Boot 验证与 OpenAPI 集成实战：从校验规则到文档生成](docs/blog/030.md)
* [031-缓存模块-RedisTemplate工具的租户隔离设计：自动Key前缀机制](docs/blog/031.md)
* [032-缓存模块-基于Redis Bitmap的用户行为统计实战：签到与日活分析](docs/blog/032.md)
* [033-缓存模块-基于 Redisson 的租户隔离 Redis Key 前缀设计](docs/blog/033.md)
* [034-公共模块-基于SpEL的方法参数表达式求值器设计与实现](docs/blog/034.md)
* [035-缓存模块-Redisson 分布式锁实战：可重入锁与阻塞锁的设计与实现](docs/blog/035.md)
* [036-缓存模块-基于 Redis 自定义缓存锁的设计与实现](docs/blog/036.md)
* [037-缓存模块-基于 Guava Striped 的声明式本地锁设计与实现](docs/blog/037.md)
* [038-验证码模块-基于 Hutool 的 Spring Boot 验证码组件设计与实现](docs/blog/038.md)
* [039-验证码模块-天意验证码（Tianai Captcha）Spring Boot 自动配置深度解析](docs/blog/039.md)
* [040-验证码模块-验证码请求过滤器（CaptchaRequestFilter）设计与实现解析](docs/blog/040.md)  d                                                                               
* [041-公共模块-分布式唯一ID生成器设计与实现：一款灵活可扩展的雪花算法框架](docs/blog/041.md)
* [042-数据模块-Mybatis Plus 数据库级租户：基于多数据源路由的动态隔离实现](docs/blog/042.md)
* [043-数据模块-基于 Spring Data JPA 的企业级数据访问层设计——实体、审计、状态与服务抽象](docs/blog/043.md)
* [044-Web模块-基于 Google Authenticator 的 TOTP 双因素认证框架设计与实现](docs/blog/044.md)
* [045-Crypto模块-设计一个可扩展的加解密框架：策略模式与工厂模式实战](docs/blog/045.md)
* [046-Crypto模块-Spring Boot 自动配置进阶：按需装配加解密处理器](docs/blog/046.md)
* [047-Crypto模块-基于 Hutool 的常见加解密算法封装与密钥自动生成](docs/blog/047.md)
* [048-Crypto模块-Spring Boot 请求体自动解密：@Crypto 注解 + RequestBodyAdvice 实现](docs/blog/048.md)
* [049-Crypto模块-前后端混合加密API实战：基于Spring Boot的AES+RSA安全传输方案](docs/blog/049.md)
* [050-功能模块-基于 Redis Bitmap 的高性能签到系统设计](docs/blog/050.md)
* [051-缓存模块-基于 StringRedisTemplate 的多租户 Key 隔离设计与实践——以 RedisBitmapUtils 为例](docs/blog/051.md)
* [052-核心模块-Java线程池封装实践：`ExecutorServiceHolder` 设计与实现](docs/blog/052.md)
* [053-核心模块-Java枚举缓存与ORM集成实践](docs/blog/053.md)
* [054-核心模块-工厂模式的“Bean工具化”设计：从静态工具到Spring托管Bean的演进](docs/blog/054.md)
* [055-调度模块-Spring动态任务调度框架的设计与实现](docs/blog/055.md)
* [056-调度模块-RunnableDecorator – 任务执行的增强装饰器](docs/blog/056.md)
* [057-调度模块-分布式环境下定时任务的防重复执行方案](docs/blog/057.md)
* [058-调度模块-任务生命周期事件与监听器机制](docs/blog/058.md)
* [059-调度模块-配置驱动的任务仓库 – 从 YAML 加载任务](docs/blog/059.md)
* [060-调度模块-Redisson vs Redis 原生锁：两种分布式锁实现深度对比](docs/blog/060.md)
* [061-调度模块-领域驱动的任务调度架构设计与分层实践](docs/blog/061.md)
* [062-调度模块-任务全生命周期管理 —— 从启动到追踪的完整闭环](docs/blog/062.md)
* [063-调度模块-事件驱动的日志记录与高效查询体系](docs/blog/063.md)
* [064-缓存模块-两级缓存实战：基于 Caffeine 和 Redis 的多级缓存设计与实现](docs/blog/064.md)
* [065-缓存模块-Hibernate二级缓存自定义实现：基于Spring Cache的多级缓存适配器](docs/blog/065.md)
* [066-调度模块-基于Spring Boot的分布式定时任务框架集成：PowerJob与XXL-JOB自动配置解析](docs/blog/066.md)
* [067-公共模块-构建优雅的Java异常处理框架：从错误码到统一响应](docs/blog/067.md)
* [068-公共模块-Spring Boot 全局异常处理与参数校验实战（上）：架构设计与响应封装](docs/blog/068.md)
* [069-公共模块-Spring Boot 全局异常处理与参数校验实战（下）：校验异常精细化处理与 WebFlux 适配](docs/blog/069.md)
* [070-Web模块-Spring MVC TOTP 二次认证拦截器：设计与源码深度解析](docs/blog/070.md)
* [071-验证码模块-基于Spring拦截器的验证码认证设计思想](docs/blog/071.md)
* [072-验证码模块-验证码认证拦截器实现解析与扩展实战](docs/blog/072.md)
* [073-示例-基于Redis分布式锁的定时任务调度实践](docs/blog/073.md)
* [074-示例-基于Redisson的分布式锁在定时任务中的实践与异常模拟](docs/blog/074.md)
* [075-示例-基于自定义的定时任务框架实战详解](docs/blog/075.md)
* [076-核心模块-构建优雅的Java异常处理框架：从错误码到全局异常处理](docs/blog/076.md)
* [077-消息模块-基于 Redis List 的轻量级消息队列框架设计解析](docs/blog/077.md)
* [078-消息模块-基于 Redis ZSet 的延迟消息队列设计与实现](docs/blog/078.md)
* [079-消息模块-基于 Redis Stream 的高可靠消息队列实现——Spring Data Redis 实战解析](docs/blog/079.md)  
* [080-缓存模块-Spring Cache缓存键前缀设计与租户隔离实践](docs/blog/080.md)
* [081-缓存模块-基于 Redis + AOP 的幂等性守卫设计与实现](docs/blog/081.md)
* [082-缓存模块-基于 Redis Lua 脚本实现分布式锁与原子操作实战](docs/blog/082.md)
* [083-消息模块-Spring Cloud Stream 多中间件适配实战——从代码结构看消息驱动设计](docs/blog/083.md)
* [084-消息模块-深入 Spring Cloud Stream 配置——Kafka、RabbitMQ、NATS 横向对比](docs/blog/084.md)
* [085-消息模块-从 SMS 示例看函数式消息编程与 StreamBridge 使用](docs/blog/085.md)
* [086-对象存储模块-基于Spring Boot的文件存储模块监控设计与实现](docs/blog/086.md)
* [087-对象存储模块-基于 x-file-storage 构建 Spring Boot 文件存储服务：从设计到实践](docs/blog/087.md)
* [088-OAuth模块-认证核心框架架构解析：oauth-core 的自动装配、配置模型与拦截器注册](docs/blog/088.md)
* [089-OAuth模块-API Key 双窗口限流深度解析：Redis Lua 原子计数与请求拦截链路](docs/blog/089.md)
* [090-OAuth模块-API Key 限流开箱即用：examples-oauth 接入实战与效果演示](docs/blog/090.md)
* [091-功能模块-API Key 管理功能模块解析：feature-sa-token 架构设计与数据库持久化](docs/blog/091.md)
* [092-功能模块-API Key 生命周期管理实战：创建、更新、查询与删除的完整实现](docs/blog/092.md)

## 参与贡献

- 提交 Issue 或 Pull Request 前，请先阅读 `.gitee/ISSUE_TEMPLATE` 中的模板；
- 代码风格由 Spotless 统一：Java 使用 `google-java-format`，`pom.xml` 使用 `sortPom`，构建时会校验格式；
- 构建时会通过 `git-build-hook-maven-plugin` 配置 `config/githooks` 下的 Git hooks；
- 新增或调整模块能力时，请同步更新对应模块的 `README.md`（功能、自动配置、配置项、使用示例），保持文档与代码一致；
- 提交前建议执行：

```bash
./mvnw spotless:apply
./mvnw clean package
```

## 许可证

本项目基于 [MIT License](https://www.opensource.org/licenses/mit-license.php) 开源。

## 交流与反馈

- Issue：[Gitee Issues](https://gitee.com/yunjiao-source/tutorials4j/issues)
- 公众号与前端仓库见上方“源代码”“公众号”章节。