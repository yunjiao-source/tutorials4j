# 工具箱离线 IP 归属地模块（toolkit-ip2region）

> `yunjiao-source.tutorials4j.toolkit:toolkit-ip2region`：基于 ip2region 离线 xdb 数据的 IPv4/IPv6 归属地查询组件，支持缓存策略、懒加载、预热与优雅关闭。

## 模块简介

toolkit-ip2region 把 ip2region 的离线查询能力封装为 Spring 组件。它同时加载 IPv4 与 IPv6 两个 xdb 数据文件，读取业务配置的缓存策略、查询线程数、缓存切片大小与公平锁选项，并对外提供 `search(String ip)`。

模块位于 toolkit 基础层，依赖 toolkit-core；工程中 `service-uaa` 的登录事件组件使用它记录登录来源。模块自带 `ip2region/ip2region_v4.xdb` 与 `ip2region/ip2region_v6.xdb`，默认从 classpath 加载。

适用于需要离线 IP 归属地、不希望依赖外部 HTTP 查询服务的登录审计、风控与地域统计场景。默认首次查询时才加载数据文件；打开预热后会在启动阶段加载。

## 核心功能

- 自动配置注册 `Ip2RegionSearcher`，并把 `tutorials4j.toolkit.ip2region.*` 绑定到 `Ip2RegionToolkitProperties`。
- 同时支持 IPv4 与 IPv6：分别提供 `v4xdb`、`v6xdb` 数据文件路径，以及 `v4`、`v6` 两组查询参数。
- 查询缓存策略由 `CachePolicy` 指定：`NoCache`、`VIndexCache`、`BufferCache`，枚举序号会传给 ip2region 的 `Config.setCachePolicy`。
- 每个地址族可配置 `searchers`（默认 20）、`cacheSliceBytes`（默认 50MB）与 `fairLock`（默认 false）。
- `Ip2RegionSearcher` 实现 `InitializingBean` 与 `DisposableBean`：`warmUp` 为 true 时在 `afterPropertiesSet` 中预热，容器关闭时调用 `destroy` 释放资源。
- 懒加载采用 `volatile` 字段 + 对象锁 + 双重检查；初始化失败不会缓存失败的实例，后续查询可重试。
- `search` 对空白 IP 直接返回 `null`；查询过程中捕获 `InetAddressException`、`IOException`、`InterruptedException` 并记录错误日志后返回 `null`。
- 关闭时通过 `AtomicBoolean` 保证只执行一次关闭动作，使用 `closeTimeout` 等待在途查询，关闭后禁止再次初始化。
- `closeTimeout` 为空时按 0 毫秒处理；默认关闭超时为 10 秒。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `autoconfigure.Ip2RegionToolkitAutoConfiguration` | 注册查询组件并启用配置属性 |
| `autoconfigure.Ip2RegionToolkitProperties` | `tutorials4j.toolkit.ip2region` 配置根，含 `v4`/`v6` 嵌套参数 |
| `component.Ip2RegionSearcher` | IPv4/IPv6 查询、懒加载、预热与关闭 |
| `CachePolicy` | 查询缓存策略枚举 |
| `src/main/resources/ip2region/ip2region_v4.xdb` | 默认 IPv4 离线数据文件 |
| `src/main/resources/ip2region/ip2region_v6.xdb` | 默认 IPv6 离线数据文件 |
| `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` | 自动配置注册文件 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| `tutorials4j.toolkit.ip2region.autoconfigure.Ip2RegionToolkitAutoConfiguration` | 没有 `@ConditionalOnClass`、`@ConditionalOnProperty`、`@ConditionalOnWebApplication` 条件；`@EnableConfigurationProperties(Ip2RegionToolkitProperties.class)` | 创建 `Ip2RegionSearcher(Ip2RegionToolkitProperties)` Bean；数据文件只在首次查询或预热时加载 |

### 自动配置注册

`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 中注册了 `tutorials4j.toolkit.ip2region.autoconfigure.Ip2RegionToolkitAutoConfiguration`。

### 覆盖与关闭

本模块没有 `@ConditionalOnMissingBean`，也没有 `enabled` 之类的开关。`warm-up` 只控制是否提前初始化，不控制 Bean 是否创建。需要替换查询组件或关闭自动配置时，应排除自动配置并自行装配；声明同类型 Bean 不会让默认装配自动退让：

```yaml
spring:
  autoconfigure:
    exclude: tutorials4j.toolkit.ip2region.autoconfigure.Ip2RegionToolkitAutoConfiguration
```

## 配置项

前缀为 `tutorials4j.toolkit.ip2region`。下表默认值来自属性类字段初值；数据文件的默认位置以 classpath 资源形式提供。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `tutorials4j.toolkit.ip2region.warm-up` | boolean | `false` | 启动时是否预热并初始化查询实例 |
| `tutorials4j.toolkit.ip2region.close-timeout` | Duration | `10000ms` | 关闭 ip2region 实例时的等待超时时间 |
| `tutorials4j.toolkit.ip2region.v4xdb` | String | `classpath:/ip2region/ip2region_v4.xdb` | IPv4 离线数据文件位置 |
| `tutorials4j.toolkit.ip2region.v6xdb` | String | `classpath:/ip2region/ip2region_v6.xdb` | IPv6 离线数据文件位置 |
| `tutorials4j.toolkit.ip2region.v4.cache-policy` | CachePolicy | `VIndexCache` | IPv4 查询缓存策略 |
| `tutorials4j.toolkit.ip2region.v4.searchers` | int | `20` | IPv4 查询线程数 |
| `tutorials4j.toolkit.ip2region.v4.cache-slice-bytes` | DataSize | `50MB` | IPv4 向量索引缓存切片大小 |
| `tutorials4j.toolkit.ip2region.v4.fair-lock` | boolean | `false` | IPv4 查询是否使用公平锁 |
| `tutorials4j.toolkit.ip2region.v6.cache-policy` | CachePolicy | `VIndexCache` | IPv6 查询缓存策略 |
| `tutorials4j.toolkit.ip2region.v6.searchers` | int | `20` | IPv6 查询线程数 |
| `tutorials4j.toolkit.ip2region.v6.cache-slice-bytes` | DataSize | `50MB` | IPv6 向量索引缓存切片大小 |
| `tutorials4j.toolkit.ip2region.v6.fair-lock` | boolean | `false` | IPv6 查询是否使用公平锁 |

## 快速开始

### Maven 依赖

```xml
<dependency>
    <groupId>yunjiao-source.tutorials4j.toolkit</groupId>
    <artifactId>toolkit-ip2region</artifactId>
    <version>${revision}</version>
</dependency>
```

### 最简配置

默认的 classpath xdb 文件可直接使用，不需要任何 YAML。若需要启动预热或调整缓存策略，可使用：

```yaml
tutorials4j:
  toolkit:
    ip2region:
      warm-up: true
      v4:
        cache-policy: VIndexCache
      v6:
        cache-policy: VIndexCache
```

`cache-policy` 取值为 `CachePolicy` 的三个枚举常量；不配置时两个地址族都使用 `VIndexCache`。

## 依赖关系

- 本工程模块：`toolkit-core`（使用 `PropertyConsts`、`ResourceUtils`）；通过它会同时加载 `ToolkitAutoConfiguration`，该自动配置需要 `Tracer` Bean。
- 关键第三方库：`org.lionsoul:ip2region`（3.3.7，由根 POM 统一管理）。
- 数据资源：模块自带 v4/v6 两个 xdb 文件，随依赖进入应用 classpath。

## 注意事项与扩展

- `doInit` 一次性创建同时包含 IPv4 与 IPv6 配置的 ip2region 实例，因此首次初始化会同时加载两个 xdb 文件；即使只查询 IPv4，v6 文件也必须可用。
- 初始化时调用 `ResourceUtils.getInstance().getResource(...).getFile()`，要求 `v4xdb`/`v6xdb` 能解析为文件系统上的文件；当资源位于不可展开的 JAR 中时，`getFile()` 可能失败。生产部署应使用可解析的路径（例如外部文件或解包目录）。
- `warm-up=true` 时初始化在 `afterPropertiesSet` 中执行，初始化失败会导致应用启动失败；默认懒加载时，首次查询才承担加载耗时。
- `destroy` 通过 `AtomicBoolean` 只关闭一次，关闭后再次查询会从 `getIp2Region` 抛出 `IllegalStateException`，而 `search` 不捕获该异常，因此不能把关闭后的调用当作普通查询失败处理。
- `search` 捕获 `InterruptedException` 后没有恢复线程的中断标志；对中断敏感的上层调用需要自行注意。
- 关闭超时默认 10 秒；`closeTimeout` 配置为 `null` 时源码按 0 毫秒处理。`cacheSliceBytes` 通过 `Math.toIntExact` 转为 int，极大值会直接抛异常。
- 自动配置没有 Bean 回退条件；同一应用只有一个默认 `Ip2RegionSearcher`。若要支持多套数据文件或多实例，需要排除默认自动配置并自行创建 `Ip2RegionSearcher`。
- `CachePolicy` 的取值直接以 `ordinal()` 传入 ip2region，增删枚举项会改变与底层缓存模式的对应关系，扩展时需保持顺序语义。

## 相关文档

暂无。
