# RAG 检索增强服务

> 覆盖文档读取、切分、向量化、混合检索、查询改写、路由与图谱问答的 RAG 示例服务，`artifactId` 为 `service-ai-rag`（`yunjiao-source.tutorials4j.service`）。

## 模块简介

`service-ai-rag` 是 `service` 聚合工程中的可执行 Spring Boot 服务，默认端口 `9806`。它把 RAG 的常见环节拆成可独立调用的组件和 HTTP 端点：文档读取策略工厂、文本清洗、多种切分器、DashScope 向量化与 PgVector 存储、Elasticsearch 关键词检索、Neo4j 图谱检索、RRF/重排、查询改写、数据源路由、Text-to-SQL 和模块化 RAG Advisor。

服务依赖 Spring AI 的 `EmbeddingModel`、`VectorStore`、`PgVectorStore` 与 `ChatModel`，依赖 Spring Data Elasticsearch/Neo4j 访问外部存储，并通过 `assembly-resource-service-starter` 获得 Web、Nacos、监控等基础设施能力。`toolkit-oss` 提供对象存储依赖，当前 Java 源码未直接引用，仅 Nacos 示例配置了 x-file-storage/MinIO。

典型使用场景是学习与验证 RAG 各阶段：先用读取/切分端点观察 Document 与 metadata，再用向量或混合检索获取片段，最后通过 `QuestionAnswerAdvisor`、`RetrievalAugmentationAdvisor` 或手写模板拼接上下文并调用模型回答。

## 核心功能

- 文档读取：`DocumentReaderFactory` 按顺序匹配 `DocumentReaderStrategy`，支持 `.txt/.tex/.text`（TextReader）、`.json`（JsonReader）、`.html/.htm`（Jsoup，仅 `p` 段落并提取链接与 author/date）、`.md`（Markdown）、`.pdf`（段落式 PDF，每页一个 Document）、`.doc/.docx`（Tika）。
- 文档清洗：`DocumentCleaner.cleanDocuments` 压缩空白、去除特殊符号、按换行去重段落，并用 `doc.mutate()` 保留 metadata。
- 文本切分：控制器演示 Token、递归字符、句子、Markdown 标题、Word 标题五种切分；自定义 `MarkdownHeaderTextSplitter` 支持父子分段（`chunkId`/`parentChunkId`），`WordHeaderTextSplitter` 支持标题级别、块大小与重叠。
- 向量化与存储：`EmbeddingService` 调用 `EmbeddingModel.embed` 并分批（每批 9 条）写入 `VectorStore`；相似度检索默认 topK=5、阈值 0.5。
- 向量检索问答：`RetrieverController` 提供直接片段查询、手写提示词问答与 `QuestionAnswerAdvisor` 版本；Advisor 使用 `PgVectorStore`，topK=5、阈值 0.5、DashScope `topP=0.7`，自定义了“无上下文”提示词。
- 元数据检索：`MetadataController` 使用 `fileName == '...'` 过滤表达式，并演示通过 `qa_filter_expression` 传给 Advisor 过滤。
- 混合检索：`HybridController` 将文档同时写入 Elasticsearch（索引 `rag_docs`，IK 分词）与向量库；支持 ES 检索、向量检索、RRF 融合、DashScope `gte-rerank-v2` 重排以及“改写问题 + 混合检索 + 生成回答”。
- 查询改写：`QueryRewriteService` 实现问题分解、富化、多样化、Step-Back 与组合改写；`RewriteController` 对比普通 RAG 与改写后多查询 RAG。
- 路由与 Text-to-SQL：`QueryRouteService` 让模型在 `VECTOR`/`GRAPH`/`RELATIONAL` 中分类，`RouterController` 按结果分发；`SqlQueryService` 基于固定 `staff_info`/`dept_info` 表结构生成 SQL。
- 图谱与模块化 RAG：`GraphController`/`GraphService` 读写 Neo4j 电影-导演关系；`ModularController` 用 `RetrievalAugmentationAdvisor` 组合 `VectorStoreDocumentRetriever`、查询改写、多查询扩展与上下文增强。

## 核心类与目录

| 类/包 | 说明 |
| --- | --- |
| `tutorials4j.service.ai.rag.AiRagServiceApplication` | 启动类，`@SpringBootApplication`，组件扫描根为 `tutorials4j.service.ai.rag`。 |
| `...rag.reader.DocumentReaderFactory` / `*ReaderStrategy` | 策略模式读取不同文件类型；工厂按顺序调用第一个 `supports` 的策略。 |
| `...rag.cleaner.DocumentCleaner` | 文档文本清洗与段落去重。 |
| `...rag.splitter.MarkdownHeaderTextSplitter` | 按 Markdown 标题切分并传递 metadata，支持父子分段。 |
| `...rag.splitter.WordHeaderTextSplitter` / `OverlapParagraphTextSplitter` | Word 标题切分、按字符块重叠切分。 |
| `...rag.embedding.EmbeddingService` | 向量化、分批入库、相似度检索。 |
| `...rag.es.ElasticSearchService` / `EsDocumentChunk` | 创建 `rag_docs` 索引、单条/批量写入、按关键词检索。 |
| `...rag.rerank.RerankUtil` | `rrfFusion` 与调用 DashScope 重排接口的 `rerankFusion`。 |
| `...rag.rewriter.QueryRewriteService` | 查询分解/富化/多样化/Step-Back/组合改写。 |
| `...rag.router.QueryRouteService` / `VectorDatabaseService` / `GraphDatabaseService` / `RelationalDatabaseService` | 数据源分类；后三个路由实现当前返回模拟文本。 |
| `...rag.generate.SqlQueryService` | 固定表结构的 Text-to-SQL 与 JDBC 查询方法。 |
| `...rag.repository.MovieGraphRepository` / `GraphService` / `model.*` | Neo4j 电影/导演模型与“同导演其他作品”查询。 |
| `...rag.controller.*` | 切分、向量、检索、元数据、混合、改写、路由、生成、图谱、模块化 RAG 端点。 |
| `src/main/resources/files` | 演示文档：两个 PDF、一个 Markdown；README 与测试中引用的其他文件需以实际资源为准。 |

## 自动配置

### 自动配置类

| 自动配置类 | 生效条件 | 主要装配内容 |
| --- | --- | --- |
| 无（本模块未定义 `@Configuration`、`@AutoConfiguration` 或 `AutoConfiguration.imports`） | — | 本模块只提供 `@Component`/`@Service`/`@RestController` 与 `@ConfigurationProperties` 之外的自定义 Bean（均为组件扫描）。 |
| Spring AI / Spring Boot starter 自动配置 | 对应 starter 在类路径且外部配置满足条件 | DashScope `ChatModel`/`EmbeddingModel`、`PgVectorStore`、`ElasticsearchClient`、Neo4j 模板与仓储等由依赖自动装配；类名与条件以 starter 为准。 |

### 自动配置注册

本模块没有自有 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`。启动入口为 `AiRagServiceApplication`，通过 `@SpringBootApplication` 扫描 `tutorials4j.service.ai.rag` 下的读取器、清洗器、切分器、服务与控制器。

`ElasticSearchService` 在 `@PostConstruct` 中检查并创建 `rag_docs` 索引（失败只记录错误）；`RetrieverController`、`MetadataController`、`RewriteController`、`ModularController` 在 `InitializingBean` 中构建各自的 `ChatClient`。这些属于组件初始化，不是自动配置注册。

### 覆盖与关闭

- 本模块没有自有开关或 `@ConfigurationProperties`；向量库、ES、Neo4j、模型均由外部 Nacos 配置与 starter 自动配置控制。
- PgVector 的索引类型、维度、表名等由 `spring.ai.vectorstore.pgvector.*` 决定；ES 索引名在 `ElasticSearchService` 中硬编码为 `rag_docs`，无法通过配置修改。
- RAG 相关 Bean（`EmbeddingService`、读取器、切分器、路由服务等）均为无条件的组件；替换实现需要处理 Bean 冲突或改代码。
- `dromara.x-file-storage.*` 由 `toolkit-oss` 依赖/示例配置提供，但当前 RAG 代码未直接调用对象存储；是否生效取决于引入的自动配置与 Nacos 配置。
- 外部存储不可用会影响对应功能：ES 初始化失败会被捕获，但检索接口会失败；Neo4j 仓储与 PgVector 依赖对应连接。生产部署前需确认服务配置。

## 配置项

本模块没有自有 `@ConfigurationProperties`、`@Value`。下表“示例”值来自 `docs/nacos/service-ai-rag.yaml` 与 `application.yml`；其他值以实际部署配置为准。

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `server.port` | int | `9806` | 服务端口。 |
| `server.shutdown` | String | `graceful` | 优雅停机。 |
| `spring.application.name` | String | `service-ai-rag` | 服务名，用于 Nacos。 |
| `spring.config.import` | List | 见下文 | 导入 common 组环境、基础、监控、日志、Redis（`datasource`、`jpa` 被注释）及 `service-ai-rag.yaml`；示例中的 `service-ai-rag.yaml` 提供了数据源等配置。 |
| `spring.cloud.nacos.discovery.*` | String | `${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}` 等 | Nacos 地址、命名空间、分组与认证。 |
| `spring.neo4j.{uri,authentication.username,authentication.password}` | String | 示例 `bolt://localhost:7687`、`neo4j`、示例密码 | Spring Data Neo4j 连接；示例为本地明文，生产必须替换。 |
| `spring.datasource.{url,username,password}` | String | 示例 `jdbc:postgresql://localhost:5432/tutorials4j`、`postgres`、示例密码 | PostgreSQL/PgVector 数据源。 |
| `spring.elasticsearch.{uris,username,password}` | String | 示例 `http://localhost:9200`、`elastic`、示例密码 | Elasticsearch 连接。 |
| `spring.ai.vectorstore.pgvector.{index-type,distance-type,dimensions,max-document-batch-size,initialize-schema,table-name}` | String/int/boolean | 示例 `HNSW`、`COSINE_DISTANCE`、`1024`、`9`、`true`、`vector_st` | Spring AI PgVector 向量存储配置。 |
| `spring.ai.dashscope.{api-key,chat.model}` | String | 示例 `${BL_API_KEY}`、`qwen4-max` | DashScope 模型配置；示例未显式指定 embedding 模型名，`EmbeddingModel` 由 DashScope starter 配置决定。 |
| `spring.data.redis.*` | Object | 以 Nacos `redis.yaml` 为准 | application.yml 导入了 redis 配置，但当前 RAG 源码未直接使用 Redis。 |
| `dromara.x-file-storage.*` | Object | 示例 MinIO `localhost:9000`、bucket `rag` | x-file-storage 示例配置（`toolkit-oss` 依赖），当前源码无直接调用。 |
| 环境变量 `BL_API_KEY` | 环境变量 | 无默认 | `RerankUtil` 直接通过 `System.getenv("BL_API_KEY")` 读取，非 Spring 属性；同时 Nacos 示例中的 DashScope key 也引用它。 |

## 快速开始

### 启动方式与前置条件

前置条件：JDK 21；Nacos；PostgreSQL + pgvector（`vector_st` 表，示例自动建表）；Elasticsearch（使用 IK 分词器，索引 `rag_docs`）；Neo4j；DashScope API Key（`BL_API_KEY`）。Neo4j 图谱数据可通过 `GET /graph/init` 初始化演示数据。

```bash
# 仓库根目录，Windows 使用 mvnw.cmd
./mvnw -pl service/service-ai-rag -am spring-boot:run
```

### 最简配置

```yaml
server:
  port: 9806
  shutdown: graceful

spring:
  application:
    name: service-ai-rag
  config:
    import:
      - optional:nacos:environment.yaml?group=common
      - optional:nacos:base.yaml?group=common
      - optional:nacos:management.yaml?group=common
      - optional:nacos:logger.yaml?group=common
      - optional:nacos:redis.yaml?group=common
      - optional:nacos:${spring.application.name}.yaml?group=service
  cloud:
    nacos:
      discovery:
        server-addr: ${TUTORIALS4J_NACOS_ADDR:127.0.0.1:8848}
        namespace: ${TUTORIALS4J_NACOS_NAMESPACE:public}
        group: DEFAULT_GROUP
        username: ${TUTORIALS4J_NACOS_USERNAME:nacos}
        password: ${TUTORIALS4J_NACOS_PASSWORD:nacos}
```

PgVector、Neo4j、Elasticsearch 与 DashScope 的实际参数在 Nacos 的 `service-ai-rag.yaml` 中提供，仓库示例见 [service-ai-rag.yaml](../../docs/nacos/service-ai-rag.yaml)。`application.yml` 中 `datasource.yaml`/`jpa.yaml` 当前被注释，示例通过服务级配置直接给出 PostgreSQL 连接。

## 依赖关系

- 工程内：`assembly-resource-service-starter`（Web、Nacos、监控等）、`toolkit-oss`（对象存储依赖，当前 RAG Java 源码未直接使用）。
- Spring AI：`spring-ai-rag`、`spring-ai-vector-store-advisor`、`spring-ai-pdf-document-reader`、`spring-ai-jsoup-document-reader`、`spring-ai-markdown-document-reader`、`spring-ai-tika-document-reader`、`spring-ai-starter-vector-store-pgvector`。
- 模型/存储：`spring-ai-alibaba-starter-dashscope`、`spring-boot-starter-data-elasticsearch`、`spring-boot-starter-data-neo4j`。
- 版本：模块版本 `${revision}`；Spring AI 2.1.0、Spring AI Alibaba 2.1.0.1 由根 POM 管理。

## 注意事项与扩展

- 部分端点使用 `ClassPathResource("files\\" + fileName)` 的 Windows 分隔符（`EmbeddingController`、`HybridController`），在 Linux 上可能无法定位 classpath 资源；且 `getFile()` 依赖资源以文件系统形式存在，打 fat jar 后需验证。
- `TextSplitterController` 的 `token-text-splitter`、`sentence-splitter` 接收 `path` 参数但实际固定读取 `files\Java工程师成神之路.pdf`；`markdown-header-text-splitter` 固定读取 `files\父子分片.md`，忽略外部输入。
- `word-header-text-splitter` 固定读取 `files\员工考勤休假管理标准.docx`，当前 `src/main/resources/files` 下没有该文件，调用会失败，除非部署包额外提供。
- `WordHeaderTextSplitter` 要按 Word 标题解析，需要 Document metadata 中带 `wordInputStream`；当前控制器用 `DocumentReaderFactory`（Tika）读取 docx，未写入该 metadata，会走纯文本兜底逻辑。
- `DocumentCleaner` 先把所有空白（含换行）压成空格，之后又按 `\n` 拆分去重，段落去重实际可能不生效；需要段落级去重时应调整处理顺序。
- 元数据过滤使用 `fileName`，而 `MarkdownReaderStrategy`/`JsoupReaderStrategy` 写入的键是 `filename`；实际能否命中过滤条件取决于入库 metadata。
- ES 索引依赖 IK 分词器（`ik_max`/`ik_smart`），索引固定 `rag_docs`，默认只做 `match` 查询、返回 5 条；`ElasticSearchService.init` 会吞掉建索引异常，ES 不可用时问题会在检索阶段暴露。
- `RerankUtil.rerankFusion` 实际调用 DashScope 文本重排接口，请求体模型为 `gte-rerank-v2`（方法注释写的是 qwen3-rerank）；密钥从环境变量 `BL_API_KEY` 读取，接口超时为连接 5s、读取 10s。
- 路由服务 `VectorDatabaseService`、`GraphDatabaseService`、`RelationalDatabaseService` 当前仅返回模拟文本；图谱端点使用真实 Neo4j，`/router/query` 中的 `GRAPH` 分支并 **不** 调用 `GraphService`。
- `SqlQueryService.sqlQuery` 未暴露到控制器；`/generate/sql` 只返回生成的 SQL 文本，未做执行与安全校验。提示词中固定了 `staff_info`/`dept_info` 表结构，迁移到真实库时需同步修改。
- 本模块 `application.yml` 未导入 `security.yaml`，源码也未配置方法级鉴权；对外开放哪些端点需由网关或部署侧访问控制决定。

## 相关文档

暂无。
