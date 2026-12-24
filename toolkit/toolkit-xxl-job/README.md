# XXL-JOB 调度工具包

> 用 Spring Boot 配置属性自动装配 XXL-JOB 执行器的调度工具包（`toolkit-xxl-job`）。

## 模块简介

本模块把 XXL-JOB 执行器（`XxlJobSpringExecutor`）的初始化从代码搬到配置文件：调度中心地址、超时、执行器 AppName、Token、注册地址、日志路径、日志保留天数等均由 `tutorials4j.toolkit.xxl-job` 前缀下的属性绑定，自动配置负责创建执行器并逐项赋值。

模块位于 `toolkit` 聚合下，依赖 `toolkit-core` 与 `xxl-job-core`。它只负责执行器侧的接入，调度中心的部署与任务管理由 XXL-JOB 自身完成；执行器启动后会按 `app-name` 向调度中心注册并接收任务。

适用场景：微服务中需要统一接入 XXL-JOB 的任务执行节点；希望仅通过 Nacos/配置文件调整执行器参数；需要在默认装配后追加定制逻辑的工程。

## 核心功能

- 绑定 `tutorials4j.toolkit.xxl-job` 下的 `admin` 与 `executor` 两组配置。
- 自动创建 `XxlJobSpringExecutor` Bean，并调用其 setter 写入调度中心地址、超时、AppName、IP、端口、Token、日志路径、日志保留天数与启用开关。
- `admin.timeout` 为 `Duration`，装配时按秒转换为 `int` 写入 executor。
- `executor.log-retention-days` 为 `Period`，装配时取 `getDays()` 写入日志保留天数。
- 提供 `XxlJobSpringExecutorCustomizer` 扩展点，在属性赋值完成后按 `customizers.stream().sorted()` 顺序回调。
- 执行器启用开关 `executor.enabled` 透传到 `XxlJobSpringExecutor.setEnabled(...)`。
- 自动配置通过 `AutoConfiguration.imports` 注册，无需手工声明 Bean。
- 依赖 `toolkit-core` 复用统一配置前缀常量。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.toolkit.xxljob.autoconfigure.XxlJobProperties` | 绑定 `admin` / `executor` 配置，含嵌套内部类 |
| `tutorials4j.toolkit.xxljob.autoconfigure.XxlJobToolkitAutoConfiguration` | 创建并配置 `XxlJobSpringExecutor` |
| `tutorials4j.toolkit.xxljob.support.XxlJobSpringExecutorCustomizer` | 执行器定制器函数式接口 |
| `src/main/resources/META-INF/spring/...AutoConfiguration.imports` | 自动配置注册清单 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `XxlJobToolkitAutoConfiguration` | 无 `@ConditionalOn*` 条件（`@AutoConfiguration` + `@EnableConfigurationProperties`） | 启用 `XxlJobProperties`，注册 `XxlJobSpringExecutor`，应用属性并回调定制器 |

该类没有 `@ConditionalOnProperty`、`@ConditionalOnMissingBean` 或其他类路径条件，类路径要求由 `xxl-job-core` 强依赖保证。

### 自动配置注册

`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 登记 `XxlJobToolkitAutoConfiguration`，引入本模块后自动生效。

### 覆盖与关闭

- 关闭执行器可通过 `tutorials4j.toolkit.xxl-job.executor.enabled=false`，该值会传给 `XxlJobSpringExecutor.setEnabled(false)`；Bean 仍由自动配置创建。
- 本模块没有对 `XxlJobSpringExecutor` Bean 使用 `@ConditionalOnMissingBean`，不能声明同类型 Bean 直接覆盖；可改为排除 `XxlJobToolkitAutoConfiguration` 后自行声明。
- 扩展点是在执行器创建后修改其配置：实现 `XxlJobSpringExecutorCustomizer` 并注册为 Bean。
- 无模块级 `@ConditionalOnProperty` 开关；排除自动配置需使用 `spring.autoconfigure.exclude`。

## 配置项

前缀：`tutorials4j.toolkit.xxl-job`（`XxlJobProperties`）。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `admin.addresses` | `String` | `http://127.0.0.1:8081` | 调度中心地址，多个地址用逗号分隔 |
| `admin.timeout` | `Duration` | `5s` | 调度中心通讯超时时间，装配时转为秒 |
| `executor.enabled` | `boolean` | `true` | 执行器启用开关 |
| `executor.app-name` | `String` | `xxl-job-executor-sample` | 执行器 AppName，作为心跳注册分组依据 |
| `executor.access-token` | `String` | `default_token` | 调度中心通讯 Token |
| `executor.ip` | `String` | 无 | 执行器 IP，为空时由 XXL-JOB 自动获取 |
| `executor.port` | `int` | `9999` | 执行器端口，小于等于 0 时由框架自动获取 |
| `executor.address` | `String` | 无 | 执行器注册地址；当前自动配置未写入执行器 |
| `executor.log-path` | `String` | `xxl-job-logs` | 执行器日志文件磁盘路径 |
| `executor.log-retention-days` | `Period` | `30d` | 日志保存天数，装配时取天数 |
| `executor.excluded-package` | `String` | `org.springframework` | Bean 模式扫描忽略的包前缀；当前自动配置未写入执行器 |
| `executor.glue-enabled` | `boolean` | `true` | 是否启用 GLUE 模式任务；当前自动配置未写入执行器 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-xxl-job</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

```yaml
tutorials4j:
  toolkit:
    xxl-job:
      admin:
        addresses: http://127.0.0.1:8081
        timeout: 5s
      executor:
        enabled: true
        app-name: ${spring.application.name}
        access-token: default_token
        port: 9999
        log-path: xxl-job-logs
        log-retention-days: 30d
        excluded-package: org.springframework
        glue-enabled: true
```

`app-name` 需在调度中心先完成执行器注册（或允许自动注册），`admin.addresses` 与 `access-token` 需与调度中心配置一致。

## 依赖关系

| 依赖 | 作用 |
| --- | --- |
| `toolkit-core` | 配置前缀常量 `PropertyConsts.PROPERTY_TOOLKIT_XXL_JOB` |
| `com.xuxueli:xxl-job-core` | `XxlJobSpringExecutor` 与 XXL-JOB 执行器核心 |

## 注意事项与扩展

- `admin.timeout` 通过 `toSeconds()` 转为 `int`，小于 1 秒的配置会被截断为 0。
- `executor.log-retention-days` 使用 `Period` 并取 `getDays()`；配置为 `30d` 等价于 30 天。
- 源码中 `executor.address`、`executor.excluded-package`、`executor.glue-enabled` 已绑定，但 `XxlJobToolkitAutoConfiguration` 没有调用对应的执行器 setter；如需生效，需要在定制器或自行装配时处理。
- 定制器执行使用 `customizers.stream().sorted()`；`XxlJobSpringExecutorCustomizer` 未实现 `Comparable`/`Ordered`，注册多个定制器时该排序可能抛出 `ClassCastException`，扩展前应先评估（源码未做排序适配）。
- 执行器 Bean 没有 `@ConditionalOnMissingBean`；如果需要完全接管执行器配置，请排除自动配置并自行声明 `XxlJobSpringExecutor`。
- 执行器启用开关只是透传，当前实现中 `enabled=false` 时仍会创建 Bean。
- XXL-JOB 版本由根 POM 的 `xxl-job.version` 管理（当前为 `3.4.2`）。

## 相关文档

- [066-调度模块-基于Spring Boot的分布式定时任务框架集成](../../docs/blog/066.md)
