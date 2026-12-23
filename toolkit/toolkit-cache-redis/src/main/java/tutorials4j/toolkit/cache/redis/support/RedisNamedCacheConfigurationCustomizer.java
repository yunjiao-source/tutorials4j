package tutorials4j.toolkit.cache.redis.support;

import org.springframework.data.redis.cache.RedisCacheConfiguration;

/**
 * Redis 命名缓存配置定制器，用于自定义缓存配置。
 *
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface RedisNamedCacheConfigurationCustomizer {
  /**
   * 定制 Redis 缓存配置。
   *
   * @param redisCacheConfiguration 待定制的缓存配置
   * @return 定制后的缓存配置
   */
  RedisCacheConfiguration customize(RedisCacheConfiguration redisCacheConfiguration);
}
