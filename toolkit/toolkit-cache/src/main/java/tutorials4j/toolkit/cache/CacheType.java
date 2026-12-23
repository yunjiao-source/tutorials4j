package tutorials4j.toolkit.cache;

/**
 * 缓存实现类型，用于选择对应的缓存管理器实现。
 *
 * @author YunJiao Yang
 */
public enum CacheType {
  /** Caffeine 本地缓存。 */
  caffeine,
  /** Redis 分布式缓存。 */
  redis;
}
