package tutorials4j.toolkit.cache.template;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.util.Assert;
import tutorials4j.toolkit.cache.CacheType;
import tutorials4j.toolkit.cache.component.CacheManagerFactory;

/**
 * 缓存模板抽象基类，基于 Spring {@link Cache} 实现缓存读写等通用操作。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public abstract class AbstractCacheTemplate<K, V> implements CacheTemplate<K, V> {
  private final String cacheName;
  private final CacheType cacheType;

  private volatile Cache cache;

  /**
   * 获取缓存实例，首次访问时懒加载。
   *
   * @return Spring 缓存实例
   * @throws IllegalArgumentException 当缓存名称为空或缓存类型为 {@code null} 时
   */
  protected Cache getCache() {
    if (cache == null) {
      synchronized (this) {
        if (cache == null) {
          Assert.hasText(cacheName, "cacheName must not be null or empty");
          Assert.notNull(cacheType, "cacheType must not be null");
          cache = CacheManagerFactory.instance.getCacheManager(cacheType).getCache(cacheName);
        }
      }
    }
    return cache;
  }

  /**
   * 写入缓存。
   *
   * @param key 缓存键
   * @param value 缓存值
   */
  @Override
  public void put(K key, V value) {
    getCache().put(key, value);
  }

  /**
   * 缓存键不存在时写入值。
   *
   * @param key 缓存键
   * @param value 缓存值
   * @return 键已存在时返回原有值，否则返回 {@code null}
   */
  @Override
  @SuppressWarnings("unchecked")
  public V putIfAbsent(K key, V value) {
    return (V) getCache().putIfAbsent(key, value);
  }

  /**
   * 读取缓存值。
   *
   * @param key 缓存键
   * @return 缓存值，不存在时返回 {@code null}
   */
  @Override
  public V get(K key) {
    return getCache().get(key, getValueClass());
  }

  /**
   * 读取缓存值，不存在时通过加载器加载。
   *
   * @param key 缓存键
   * @param valueLoader 缓存值加载器
   * @return 缓存值
   */
  @Override
  public V get(K key, Callable<V> valueLoader) {
    return getCache().get(key, valueLoader);
  }

  /**
   * 判断缓存键是否存在。
   *
   * @param key 缓存键
   * @return 存在时返回 {@code true}
   */
  @Override
  public boolean exists(K key) {
    return get(key) != null;
  }

  /**
   * 删除缓存。
   *
   * @param key 缓存键
   */
  @Override
  public void delete(K key) {
    getCache().evict(key);
  }

  /**
   * 异步获取缓存值。
   *
   * @param key 缓存键
   * @return 异步获取结果
   */
  @Override
  public CompletableFuture<?> retrieve(K key) {
    return getCache().retrieve(key);
  }

  /**
   * 异步获取缓存值，不存在时通过加载器加载。
   *
   * @param key 缓存键
   * @param valueLoader 异步缓存值加载器
   * @return 异步获取结果
   */
  @Override
  public CompletableFuture<V> retrieve(K key, Supplier<CompletableFuture<V>> valueLoader) {
    return getCache().retrieve(key, valueLoader);
  }
}
