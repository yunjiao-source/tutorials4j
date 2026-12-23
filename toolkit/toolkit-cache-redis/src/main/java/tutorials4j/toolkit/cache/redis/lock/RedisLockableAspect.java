package tutorials4j.toolkit.cache.redis.lock;

import java.lang.reflect.Method;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.context.SpelMethodBasedExpressionEvaluator;

/**
 * Redis 分布式锁切面，拦截标注 {@link RedisLockable} 的方法并在锁保护下执行。
 *
 * @author YunJiao Yang
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class RedisLockableAspect {

  private final SpelMethodBasedExpressionEvaluator spelMethodBasedExpressionEvaluator;
  private final RedisLockService redisLockService;

  /**
   * 在 Redis 分布式锁保护下执行目标方法；过期时间大于 0 时使用固定租约模式，否则使用自动续期模式。
   *
   * @param joinPoint 连接点
   * @param redisLockable 锁注解
   * @return 目标方法返回值
   * @throws Throwable 目标方法执行时抛出的异常
   */
  @Around("@annotation(redisLockable)")
  public Object around(ProceedingJoinPoint joinPoint, RedisLockable redisLockable)
      throws Throwable {
    Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
    Object[] args = joinPoint.getArgs();

    String value =
        spelMethodBasedExpressionEvaluator.getValue(
            method, args, redisLockable.key(), String.class);
    String key = generateKey(redisLockable, value);

    long expireTime = redisLockable.expireTime();

    if (expireTime > 0) {
      return redisLockService
          .fixedLease()
          .doInLock(
              key,
              Duration.of(expireTime, redisLockable.timeUnit().toChronoUnit()),
              () -> joinPoint.proceed());
    } else {
      return redisLockService.autoRenewal().doInLock(key, () -> joinPoint.proceed());
    }
  }

  private String generateKey(RedisLockable redisLockable, String argValues) {
    return DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + redisLockable.prefix() + argValues;
  }
}
