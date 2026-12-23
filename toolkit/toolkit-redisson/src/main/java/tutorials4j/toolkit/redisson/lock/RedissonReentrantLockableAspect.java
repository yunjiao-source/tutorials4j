package tutorials4j.toolkit.redisson.lock;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.context.SpelMethodBasedExpressionEvaluator;

/**
 * {@link RedissonReentrantLockable} 注解切面，解析 SpEL 锁 key 并根据过期时间选择固定租约或自动续期可重入锁。
 *
 * @author YunJiao Yang
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class RedissonReentrantLockableAspect {

  private final SpelMethodBasedExpressionEvaluator spelMethodBasedExpressionEvaluator;
  private final RedissonReentrantLockService redissonReentrantLockService;

  /**
   * 计算锁 key 并在可重入分布式锁内执行目标方法。
   *
   * @param joinPoint 切点
   * @param redissonReentrantLockable 锁注解
   * @return 目标方法返回值
   * @throws Throwable 目标方法抛出的异常
   */
  @Around("@annotation(redissonReentrantLockable)")
  public Object around(
      ProceedingJoinPoint joinPoint, RedissonReentrantLockable redissonReentrantLockable)
      throws Throwable {
    Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
    Object[] args = joinPoint.getArgs();

    String value =
        spelMethodBasedExpressionEvaluator.getValue(
            method, args, redissonReentrantLockable.key(), String.class);
    String key = generateKey(redissonReentrantLockable, value);

    TimeUnit timeUnit = redissonReentrantLockable.timeUnit();
    long waitTime = redissonReentrantLockable.waitTime();
    long expireTime = redissonReentrantLockable.expireTime();

    if (expireTime > 0) {
      return redissonReentrantLockService
          .fixedLease()
          .doInLock(
              key,
              Duration.of(waitTime, timeUnit.toChronoUnit()),
              Duration.of(expireTime, timeUnit.toChronoUnit()),
              () -> joinPoint.proceed());
    } else {
      return redissonReentrantLockService
          .autoRenewal()
          .doInLock(key, Duration.of(waitTime, timeUnit.toChronoUnit()), () -> joinPoint.proceed());
    }
  }

  private String generateKey(
      RedissonReentrantLockable redissonReentrantLockable, String argValues) {
    return DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + redissonReentrantLockable.prefix() + argValues;
  }
}
