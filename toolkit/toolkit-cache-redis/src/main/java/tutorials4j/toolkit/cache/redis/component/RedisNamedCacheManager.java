package tutorials4j.toolkit.cache.redis.component;

import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import tutorials4j.toolkit.cache.CacheErrorCode;
import tutorials4j.toolkit.cache.redis.autoconfigure.NamedCacheOptions;
import tutorials4j.toolkit.cache.redis.autoconfigure.RedisCacheToolkitProperties;

/**
 * 基于 Redis 的命名缓存管理器，按缓存名称应用独立配置创建 Redis 缓存。
 *
 * @author YunJiao Yang
 */
public class RedisNamedCacheManager extends RedisCacheManager {
  private final RedisCacheToolkitProperties properties;

  /**
   * 创建 Redis 命名缓存管理器。
   *
   * @param properties Redis 缓存配置属性
   * @param cacheWriter Redis 缓存写入器
   * @param defaultCacheConfiguration 默认缓存配置
   */
  public RedisNamedCacheManager(
      RedisCacheToolkitProperties properties,
      RedisCacheWriter cacheWriter,
      RedisCacheConfiguration defaultCacheConfiguration) {
    super(cacheWriter, defaultCacheConfiguration);
    this.properties = properties;
  }

  /**
   * 创建 Redis 命名缓存管理器并预先注册指定名称的缓存。
   *
   * @param properties Redis 缓存配置属性
   * @param cacheWriter Redis 缓存写入器
   * @param defaultCacheConfiguration 默认缓存配置
   * @param initialCacheNames 预先创建的缓存名称
   */
  public RedisNamedCacheManager(
      RedisCacheToolkitProperties properties,
      RedisCacheWriter cacheWriter,
      RedisCacheConfiguration defaultCacheConfiguration,
      String... initialCacheNames) {
    super(cacheWriter, defaultCacheConfiguration, initialCacheNames);
    this.properties = properties;
  }

  /**
   * 创建 Redis 命名缓存管理器并注册指定名称的初始缓存配置。
   *
   * @param properties Redis 缓存配置属性
   * @param cacheWriter Redis 缓存写入器
   * @param defaultCacheConfiguration 默认缓存配置
   * @param initialCacheConfigurations 初始缓存名称与配置的映射
   */
  public RedisNamedCacheManager(
      RedisCacheToolkitProperties properties,
      RedisCacheWriter cacheWriter,
      RedisCacheConfiguration defaultCacheConfiguration,
      Map<String, RedisCacheConfiguration> initialCacheConfigurations) {
    super(cacheWriter, defaultCacheConfiguration, initialCacheConfigurations);
    this.properties = properties;
  }

  /**
   * 按命名缓存配置创建 Redis 缓存，未配置的缓存直接报错。
   *
   * @param name 缓存名称
   * @param cacheConfig 缓存配置
   * @return Redis 缓存实例
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当该命名缓存未配置时
   */
  @Override
  protected RedisCache createRedisCache(String name, RedisCacheConfiguration cacheConfig) {
    Map<String, NamedCacheOptions> caches = properties.getCaches();
    if (caches == null || !caches.containsKey(name)) {
      throw CacheErrorCode.NAMED_CACHE_NOT_CONFIG.throwed().param("name", name);
    }

    NamedCacheOptions options = caches.get(name);
    cacheConfig = cacheConfig.entryTtl(options.getTimeToLive());
    if (!options.isCachingNullValues()) {
      cacheConfig = cacheConfig.disableCachingNullValues();
    }
    if (StringUtils.isNotBlank(options.getKeyPrefix())) {
      cacheConfig = cacheConfig.prefixCacheNameWith(options.getKeyPrefix());
    }
    return super.createRedisCache(name, cacheConfig);
  }
}
