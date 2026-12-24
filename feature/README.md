# Feature 功能模块

> 面向具体业务域的功能实现层：把 `toolkit` 提供的基础能力组合成可复用的「实体 / 服务 / Web / API / 组件」业务模块。

## 模块定位

`feature` 是介于通用工具（`toolkit`）与可执行微服务（`service`）之间的**业务功能层**。每个业务域通常按职责拆成多个模块，便于按需组合、避免服务之间直接共享数据库实体：

| 分层 | 职责 | 典型依赖 |
| --- | --- | --- |
| `*-entity` | JPA 实体、DTO/VO、枚举与常量 | `feature-core`、`toolkit-data-hibernate` |
| `*-service` | Repository、查询条件、业务服务 | `*-entity` |
| `*-web` | MVC 控制器与自动配置 | `*-service` / `*-component` |
| `*-api` | Spring HTTP Interface 客户端（`@HttpExchange`），供其他服务远程调用 | `toolkit-http-service`、`*-entity` |
| `*-component` | 事件监听、定时任务与跨模块组件 | `feature-bus-event`、服务层、`toolkit-xxl-job` |

各模块同样通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册自动配置，配置属性使用 `tutorials4j.feature.*` 前缀。

## 模块清单

### 核心与事件

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| feature-core | 功能层公共配置（UPMS 功能属性）、认证事件/状态与 HTTP 服务常量 | [README](./feature-core/README.md) |
| feature-bus-event | 基于 Spring Cloud Bus 的认证相关远程事件定义 | [README](./feature-bus-event/README.md) |

### UPMS 统一权限管理

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| feature-upms-entity | 用户、角色、权限、菜单、组织、客户端、OAuth2 身份、登录历史等实体与 DTO/VO | [README](./feature-upms-entity/README.md) |
| feature-upms-service | UPMS 各领域 Repository 与业务服务 | [README](./feature-upms-service/README.md) |
| feature-upms-component | 认证组件、登录计数、事件监听与 XXL-Job 任务组件 | [README](./feature-upms-component/README.md) |
| feature-upms-api | UPMS 远程调用 HTTP Interface 客户端 | [README](./feature-upms-api/README.md) |
| feature-upms-web | UPMS 管理端 REST 控制器与自动配置 | [README](./feature-upms-web/README.md) |

### Basic 基础功能

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| feature-basic-entity | 公司、配置、字典类型/字典数据等基础实体与 DTO/VO | [README](./feature-basic-entity/README.md) |
| feature-basic-service | 基础功能 Repository 与业务服务 | [README](./feature-basic-service/README.md) |
| feature-basic-api | 基础功能远程调用 HTTP Interface 客户端 | [README](./feature-basic-api/README.md) |
| feature-basic-web | 基础功能 REST 控制器与自动配置 | [README](./feature-basic-web/README.md) |

### OSS 对象存储

| 模块 | 说明 | 文档 |
| --- | --- | --- |
| feature-oss-entity | 文件与分片记录实体 | [README](./feature-oss-entity/README.md) |
| feature-oss-service | 文件记录持久化、文件服务与 x-file-storage 转换 | [README](./feature-oss-service/README.md) |
| feature-oss-api | 对象存储远程调用 HTTP Interface 客户端 | [README](./feature-oss-api/README.md) |
| feature-oss-web | 上传、下载、查询控制器与自动配置 | [README](./feature-oss-web/README.md) |

## 分层依赖关系

```text
feature-core
├── feature-bus-event ──> toolkit-bus
└── feature-upms-entity ──> feature-upms-service ──> feature-upms-web
                              │                          ▲
                              └── feature-upms-component ┘
feature-upms-api ──> feature-upms-entity（HTTP Interface 客户端，独立使用）

feature-basic-entity ──> feature-basic-service ──> feature-basic-web
feature-basic-api ──> feature-basic-entity

feature-oss-entity ──> feature-oss-service ──> feature-oss-web ──> toolkit-oss
feature-oss-api ──> feature-oss-entity
```

> 依赖方向为“上层依赖下层”：`entity` 不依赖 `service`，`service` 不依赖 `web`，从而保证实体与业务逻辑可被不同服务复用。

## 使用方式

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.feature</groupId>
    <artifactId>feature-upms-web</artifactId>
    <version>${revision}</version>
</dependency>
```

- 只需要远程调用时引入 `*-api`，只需要数据与业务逻辑时引入 `*-service`；
- `service-*` 微服务通过引入 `feature-*-web` 暴露 REST 接口，引入 `feature-*-api` 调用其他服务；
- 配置属性以 `tutorials4j.feature.*` 为前缀，具体键与默认值见各子模块 README。
