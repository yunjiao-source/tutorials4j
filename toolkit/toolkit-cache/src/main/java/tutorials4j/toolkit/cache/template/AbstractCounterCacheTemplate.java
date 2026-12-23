package tutorials4j.toolkit.cache.template;

import org.springframework.util.Assert;
import tutorials4j.toolkit.cache.CacheType;

/**
 * 计数器缓存模板基类，封装按缓存键累加计数的通用逻辑。
 *
 * @author YunJiao Yang
 */
public abstract class AbstractCounterCacheTemplate<K> extends AbstractCacheTemplate<K, Integer> {

  /**
   * 创建计数器缓存模板。
   *
   * @param cacheName 缓存名称
   * @param cacheType 缓存类型
   */
  public AbstractCounterCacheTemplate(String cacheName, CacheType cacheType) {
    super(cacheName, cacheType);
  }

  /**
   * 返回计数器值类型。
   *
   * @return {@code Integer} 类型
   */
  @Override
  public Class<Integer> getValueClass() {
    return Integer.class;
  }

  /**
   * 新计数器的初始值为 1。
   *
   * @param key 缓存键
   * @return 初始计数值 1
   */
  @Override
  public Integer valueGenerator(K key) {
    return 1;
  }

  /**
   * 判断计数是否已达到或超过上限。
   *
   * @param key 缓存键
   * @param maxTimes 最大计数次数
   * @return 缓存中不存在或未达到上限时返回 {@code false}，否则返回 {@code true}
   */
  protected boolean check(K key, long maxTimes) {
    Integer index = get(key);
    if (index == null) {
      return false;
    }

    return index >= maxTimes;
  }

  /**
   * 对指定键计数并返回累加后的计数。
   *
   * @param key 缓存键
   * @return 累加后的计数值
   * @throws IllegalArgumentException 当 key 为 {@code null} 时
   */
  public long counting(K key) {
    Assert.notNull(key, "key cannot be null");

    Integer index = get(key);
    if (index == null) {
      index = 0;
    }

    if (index == 0) {
      // 第一次读取剩余次数，因为缓存中还没有值，所以先创建缓存，同时缓存中计数为1。
      create(key);
    } else {
      index += 1;
      put(key, index);
    }

    return index;
  }
}
