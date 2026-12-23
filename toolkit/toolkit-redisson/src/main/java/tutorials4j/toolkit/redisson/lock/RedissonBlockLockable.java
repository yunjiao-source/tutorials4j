package tutorials4j.toolkit.redisson.lock;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * 阻塞式 Redisson 分布式锁注解，按 SpEL 表达式计算的 key 加锁执行方法；未配置过期时间时使用看门狗自动续期。
 *
 * @author YunJiao Yang
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RedissonBlockLockable {
  /**
   * 锁 key 的业务前缀，拼接在最终 key 之前。
   *
   * @return 锁 key 前缀，默认空字符串
   */
  String prefix() default "";

  /**
   * 计算锁 key 的 SpEL 表达式。
   *
   * @return 锁 key 表达式
   */
  String key();

  /**
   * 锁的固定租约过期时间，小于等于 0 时使用看门狗自动续期。
   *
   * @return 过期时间，默认 -1
   */
  long expireTime() default -1;

  /**
   * 过期时间的时间单位。
   *
   * @return 时间单位，默认毫秒
   */
  TimeUnit timeUnit() default TimeUnit.MILLISECONDS;
}
