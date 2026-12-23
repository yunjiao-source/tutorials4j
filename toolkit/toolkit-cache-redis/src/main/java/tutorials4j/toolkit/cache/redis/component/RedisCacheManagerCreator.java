package tutorials4j.toolkit.cache.redis.component;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.cache.CacheStatisticsCollector;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tutorials4j.toolkit.cache.CacheManagerCreator;
import tutorials4j.toolkit.cache.CacheType;
import tutorials4j.toolkit.cache.redis.autoconfigure.RedisCacheToolkitProperties;
import tutorials4j.toolkit.cache.redis.support.RedisNamedCacheConfigurationCustomizer;
import tutorials4j.toolkit.cache.redis.support.RedisNamedCacheManagerCustomizer;

/**
 * Redis 缓存管理器创建器，负责创建并复用 Redis 命名缓存管理器。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class RedisCacheManagerCreator implements CacheManagerCreator<RedisNamedCacheManager> {
  private final RedisCacheToolkitProperties properties;
  private final RedisConnectionFactory redisConnectionFactory;
  private final List<RedisNamedCacheConfigurationCustomizer>
      redisNamedCacheConfigurationCustomizers;
  private final List<RedisNamedCacheManagerCustomizer> redisNamedCacheManagerCustomizers;
  private final GenericJacksonJsonRedisSerializer genericJacksonJsonRedisSerializer;
  private RedisNamedCacheManager instance;

  /**
   * 返回 Redis 缓存类型。
   *
   * @return Redis 缓存类型
   */
  @Override
  public CacheType getCacheType() {
    return CacheType.redis;
  }

  /**
   * 获取缓存的 Redis 命名缓存管理器，不存在时创建。
   *
   * @return Redis 命名缓存管理器
   */
  @Override
  public RedisNamedCacheManager getInstance() {
    if (instance != null) {
      return instance;
    }

    synchronized (this) {
      if (instance != null) {
        return instance;
      }

      instance = newInstance();
    }

    return instance;
  }

  /**
   * 按配置创建新的 Redis 命名缓存管理器。
   *
   * @return 新的 Redis 命名缓存管理器
   */
  @Override
  public RedisNamedCacheManager newInstance() {
    var enableStatistics = properties.isEnableStatistics();
    var redisCacheWriter = RedisCacheWriter.nonLockingRedisCacheWriter(redisConnectionFactory);
    if (enableStatistics) {
      redisCacheWriter =
          redisCacheWriter.withStatisticsCollector(CacheStatisticsCollector.create());
    }

    var redisCacheConfiguration =
        RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(properties.getTimeToLive())
            // 默认使用Json序列化值
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(
                    genericJacksonJsonRedisSerializer));
    var allowNullValues = properties.isCachingNullValues();
    if (!allowNullValues) {
      redisCacheConfiguration = redisCacheConfiguration.disableCachingNullValues();
    }
    // 自定义配置
    for (RedisNamedCacheConfigurationCustomizer redisNamedCacheConfigurationCustomizer :
        redisNamedCacheConfigurationCustomizers) {
      redisCacheConfiguration =
          redisNamedCacheConfigurationCustomizer.customize(redisCacheConfiguration);
    }

    var redisNamedCacheManager =
        new RedisNamedCacheManager(properties, redisCacheWriter, redisCacheConfiguration);
    redisNamedCacheManager.setTransactionAware(false);
    // 自定义配置
    redisNamedCacheManagerCustomizers.forEach(e -> e.customize(redisNamedCacheManager));

    redisNamedCacheManager.afterPropertiesSet();
    return redisNamedCacheManager;
  }

  /**
   * 返回所创建的 Bean 类型。
   *
   * @return {@link RedisNamedCacheManager} 类型
   */
  @Override
  public Class<RedisNamedCacheManager> getBeanClass() {
    return RedisNamedCacheManager.class;
  }
}
