package tutorials4j.toolkit.cache;

import org.springframework.cache.CacheManager;
import tutorials4j.toolkit.core.function.BeanCreator;

/**
 * 缓存管理器创建器，按缓存类型创建对应的 {@link CacheManager} 实例。
 *
 * @author YunJiao Yang
 */
public interface CacheManagerCreator<T extends CacheManager> extends BeanCreator<T> {
  /**
   * 返回该创建器对应的缓存类型。
   *
   * @return 缓存类型
   */
  CacheType getCacheType();
}
