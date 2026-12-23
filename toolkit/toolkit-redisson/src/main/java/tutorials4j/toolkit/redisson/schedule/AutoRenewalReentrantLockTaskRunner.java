package tutorials4j.toolkit.redisson.schedule;

import java.time.Duration;
import java.util.Map;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.function.Lockable;
import tutorials4j.toolkit.core.function.TaskRunner;
import tutorials4j.toolkit.redisson.lock.RedissonReentrantLockService;

/**
 * 看门狗自动续期可重入锁任务运行器，按锁 key 与等待时间尝试加锁后执行任务。
 *
 * @author YunJiao Yang
 */
public interface AutoRenewalReentrantLockTaskRunner extends TaskRunner, Lockable {
  /**
   * 以看门狗自动续期可重入锁执行任务。
   *
   * @param params 任务参数
   */
  @Override
  default void run(Map<String, String> params) {
    try {
      RedissonReentrantLockService.instance
          .autoRenewal()
          .doInLock(
              DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + prefix() + key(params),
              waitTime(),
              () -> doRun(params));
    } catch (Exception e) {
      handleException(e);
    }
  }

  /**
   * 在锁内执行的任务逻辑。
   *
   * @param params 任务参数
   */
  void doRun(Map<String, String> params);

  /**
   * 自动续期可重入锁不需要过期时间。
   *
   * @return 始终返回 {@code null}
   */
  @Override
  default Duration expireTime() {
    // 不需要设置
    return null;
  }
}
