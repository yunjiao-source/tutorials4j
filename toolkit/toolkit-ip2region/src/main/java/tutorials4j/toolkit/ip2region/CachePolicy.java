package tutorials4j.toolkit.ip2region;

/**
 * ip2region 查询缓存策略，与底层 xdb 缓存模式序号一一对应。
 *
 * @author YunJiao Yang
 */
public enum CachePolicy {
  /** 不缓存，每次查询都读取 xdb 文件。 */
  NoCache,
  /** 缓存向量索引，兼顾内存占用与查询性能。 */
  VIndexCache,
  /** 将整个 xdb 数据加载到内存，查询最快但内存占用最高。 */
  BufferCache;
}
