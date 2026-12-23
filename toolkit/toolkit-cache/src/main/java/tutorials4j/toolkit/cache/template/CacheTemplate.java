package tutorials4j.toolkit.cache.template;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * 缓存模板接口，封装缓存读写、创建、删除及异步获取等通用操作。
 *
 * @author YunJiao Yang
 */
public interface CacheTemplate<K, V> {
  /**
   * 返回缓存值类型。
   *
   * @return 缓存值类型
   */
  Class<V> getValueClass();

  /**
   * 写入缓存。
   *
   * @param key 缓存键
   * @param value 缓存值
   */
  void put(K key, V value);

  /**
   * 缓存键不存在时写入值。
   *
   * @param key 缓存键
   * @param value 缓存值
   * @return 键已存在时返回原有值，否则返回 {@code null}
   */
  V putIfAbsent(K key, V value);

  /**
   * 键不存在时创建并写入值，否则读取现有值。
   *
   * @param key 缓存键
   * @return 缓存值
   */
  default V createIfAbsent(K key) {
    if (!exists(key)) {
      return create(key);
    }
    return get(key);
  }

  /**
   * 生成缓存键对应的值，不写入缓存。
   *
   * @param key 缓存键
   * @return 生成的值
   */
  V valueGenerator(K key);

  /**
   * 生成值并写入缓存。
   *
   * @param key 缓存键
   * @return 生成并写入的值
   */
  default V create(K key) {
    V value = this.valueGenerator(key);
    this.put(key, value);
    return value;
  }

  /**
   * 读取缓存值。
   *
   * @param key 缓存键
   * @return 缓存值，不存在时返回 {@code null}
   */
  V get(K key);

  /**
   * 读取缓存值，不存在时通过加载器加载。
   *
   * @param key 缓存键
   * @param valueLoader 缓存值加载器
   * @return 缓存值
   */
  V get(K key, Callable<V> valueLoader);

  /**
   * 判断缓存键是否存在。
   *
   * @param key 缓存键
   * @return 存在时返回 {@code true}
   */
  boolean exists(K key);

  /**
   * 使用值生成器生成值，并在键不存在时写入。
   *
   * @param key 缓存键
   * @return 写入成功返回 {@code true}，键已存在时返回 {@code false}
   */
  default boolean putIfAbsent(K key) {
    return putIfAbsent(key, valueGenerator(key)) == null;
  }

  /**
   * 删除缓存。
   *
   * @param key 缓存键
   */
  void delete(K key);

  /**
   * 异步获取缓存值。
   *
   * @param key 缓存键
   * @return 异步获取结果
   */
  CompletableFuture<?> retrieve(K key);

  /**
   * 异步获取缓存值，不存在时通过加载器加载。
   *
   * @param key 缓存键
   * @param valueLoader 异步缓存值加载器
   * @return 异步获取结果
   */
  CompletableFuture<V> retrieve(K key, Supplier<CompletableFuture<V>> valueLoader);
}
