package tutorials4j.toolkit.cache.redis.schedule;

import java.time.Duration;
import java.util.Map;
import tutorials4j.toolkit.cache.redis.lock.RedisLockService;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.function.Lockable;
import tutorials4j.toolkit.core.function.TaskRunner;

/**
 * 固定租约锁任务执行器，基于 Redis 固定租约锁串行执行任务。
 *
 * @author YunJiao Yang
 */
public interface FixedLeaseLockTaskRunner extends TaskRunner, Lockable {
  /**
   * 在固定租约锁保护下执行任务，并统一处理执行异常。
   *
   * @param params 任务参数
   */
  @Override
  default void run(Map<String, String> params) {
    try {
      RedisLockService.instance
          .fixedLease()
          .doInLock(
              DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + prefix() + key(params),
              expireTime(),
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
   * 固定租约模式无需指定等待时间。
   *
   * @return 始终返回 {@code null}
   */
  @Override
  default Duration waitTime() {
    // 不需要设置
    return null;
  }
}
