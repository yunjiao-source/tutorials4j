package tutorials4j.toolkit.cache.component;

import java.util.List;
import java.util.Objects;
import lombok.Setter;
import org.springframework.cache.CacheManager;
import tutorials4j.toolkit.cache.CacheErrorCode;
import tutorials4j.toolkit.cache.CacheManagerCreator;
import tutorials4j.toolkit.cache.CacheType;

/**
 * 缓存管理器工厂，根据缓存类型从已注册的创建器中获取缓存管理器。
 *
 * @author YunJiao Yang
 */
@Setter
public class CacheManagerFactory {
  /** 全局共享的工厂单例。 */
  public static final CacheManagerFactory instance = new CacheManagerFactory();

  private List<CacheManagerCreator<?>> creators;

  /**
   * 获取指定类型的缓存管理器。
   *
   * @param type 缓存类型
   * @return 对应类型的缓存管理器
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 未找到对应类型的缓存管理器时
   */
  public CacheManager getCacheManager(CacheType type) {
    for (CacheManagerCreator<?> creator : creators) {
      if (Objects.equals(type, creator.getCacheType())) {
        return creator.getInstance();
      }
    }

    throw CacheErrorCode.CACHE_MANAGER_NOT_EXIST.throwed().param("cacheType", type);
  }
}
