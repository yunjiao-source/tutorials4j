package tutorials4j.toolkit.cache.redis.support;

import tutorials4j.toolkit.cache.redis.component.RedisNamedCacheManager;

/**
 * Redis 命名缓存管理器定制器，用于在缓存管理器创建后追加自定义配置。
 *
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface RedisNamedCacheManagerCustomizer {
  /**
   * 定制 Redis 命名缓存管理器。
   *
   * @param redisNamedCacheManager 待定制的缓存管理器
   */
  void customize(RedisNamedCacheManager redisNamedCacheManager);
}
