package tutorials4j.toolkit.cache.caffeine.component;

import lombok.RequiredArgsConstructor;
import tutorials4j.toolkit.cache.CacheManagerCreator;
import tutorials4j.toolkit.cache.CacheType;
import tutorials4j.toolkit.cache.caffeine.autoconfigure.CaffeineCacheToolkitProperties;

/**
 * Caffeine 缓存管理器创建器，负责创建并复用 Caffeine 命名缓存管理器。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class CaffeineCacheManagerCreator implements CacheManagerCreator<CaffeineNamedCacheManager> {
  private final CaffeineCacheToolkitProperties properties;

  private CaffeineNamedCacheManager instance;

  /**
   * 返回 Caffeine 缓存类型。
   *
   * @return Caffeine 缓存类型
   */
  @Override
  public CacheType getCacheType() {
    return CacheType.caffeine;
  }

  /**
   * 获取缓存的 Caffeine 命名缓存管理器，不存在时创建。
   *
   * @return Caffeine 命名缓存管理器
   */
  @Override
  public CaffeineNamedCacheManager getInstance() {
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
   * 创建新的 Caffeine 命名缓存管理器。
   *
   * @return 新的 Caffeine 命名缓存管理器
   */
  @Override
  public CaffeineNamedCacheManager newInstance() {
    return new CaffeineNamedCacheManager(properties);
  }

  /**
   * 返回所创建的 Bean 类型。
   *
   * @return {@link CaffeineNamedCacheManager} 类型
   */
  @Override
  public Class<CaffeineNamedCacheManager> getBeanClass() {
    return CaffeineNamedCacheManager.class;
  }
}
