package tutorials4j.toolkit.cache.redis.component;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Redis 模板装饰器，持有并对外提供 {@link StringRedisTemplate} 与 {@link RedisTemplate} 单例。
 *
 * @author YunJiao Yang
 */
@Setter
@Getter
public class RedisTemplateDecorator {
  /** 全局共享的装饰器单例。 */
  public static final RedisTemplateDecorator instance = new RedisTemplateDecorator();

  private StringRedisTemplate stringRedisTemplate;
  private RedisTemplate<Object, Object> redisTemplate;

  /**
   * 获取单例中的字符串 Redis 模板。
   *
   * @return 字符串 Redis 模板
   */
  public static StringRedisTemplate stringRedisTemplate() {
    return instance.getStringRedisTemplate();
  }

  /**
   * 获取单例中的通用 Redis 模板。
   *
   * @return 通用 Redis 模板
   */
  public static RedisTemplate<Object, Object> redisTemplate() {
    return instance.getRedisTemplate();
  }
}
