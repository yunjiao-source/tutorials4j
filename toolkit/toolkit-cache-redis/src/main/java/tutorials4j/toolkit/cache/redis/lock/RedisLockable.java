package tutorials4j.toolkit.cache.redis.lock;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁注解，标记在方法上后会在 Redis 分布式锁保护下执行该方法。
 *
 * @author YunJiao Yang
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RedisLockable {
  /**
   * 锁 key 的自定义前缀。
   *
   * @return 前缀，默认为空字符串
   */
  String prefix() default "";

  /**
   * 计算锁 key 的 SpEL 表达式。
   *
   * @return SpEL 表达式
   */
  String key();

  /**
   * 锁的过期时间；默认 -1，此时使用自动续期模式，大于 0 时使用固定租约模式。
   *
   * @return 过期时间
   */
  long expireTime() default -1;

  /**
   * 过期时间单位。
   *
   * @return 时间单位，默认毫秒
   */
  TimeUnit timeUnit() default TimeUnit.MILLISECONDS;
}
