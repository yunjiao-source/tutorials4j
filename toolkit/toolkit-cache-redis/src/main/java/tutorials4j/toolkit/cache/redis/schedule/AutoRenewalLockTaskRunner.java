package tutorials4j.toolkit.cache.redis.schedule;

import java.time.Duration;
import java.util.Map;
import tutorials4j.toolkit.cache.redis.lock.RedisLockService;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.function.Lockable;
import tutorials4j.toolkit.core.function.TaskRunner;

/**
 * 自动续期锁任务执行器，基于 Redis 自动续期锁串行执行任务。
 *
 * @author YunJiao Yang
 */
public interface AutoRenewalLockTaskRunner extends TaskRunner, Lockable {
  /**
   * 在自动续期锁保护下执行任务，并统一处理执行异常。
   *
   * @param params 任务参数
   */
  @Override
  default void run(Map<String, String> params) {
    try {
      RedisLockService.instance
          .autoRenewal()
          .doInLock(
              DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + prefix() + key(params),
              () -> doRun(params));
    } catch (Exception e) {
      handleException(e);
    }
  }

  /**
   * 实际执行任务。
   *
   * @param params 任务参数
   */
  void doRun(Map<String, String> params);

  /**
   * 自动续期模式无需指定固定过期时间。
   *
   * @return 始终返回 {@code null}
   */
  @Override
  default Duration expireTime() {
    // 不需要设置
    return null;
  }

  /**
   * 自动续期模式无需指定等待时间。
   *
   * @return 始终返回 {@code null}
   */
  @Override
  default Duration waitTime() {
    // 不需要设置
    return null;
  }
}
