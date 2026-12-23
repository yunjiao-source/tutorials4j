package tutorials4j.toolkit.redisson.schedule;

import java.util.Map;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.function.Lockable;
import tutorials4j.toolkit.core.function.TaskRunner;
import tutorials4j.toolkit.redisson.lock.RedissonReentrantLockService;

/**
 * 固定租约可重入锁任务运行器，按锁 key、等待时间与过期时间尝试加锁后执行任务。
 *
 * @author YunJiao Yang
 */
public interface FixedLeaseReentrantLockTaskRunner extends TaskRunner, Lockable {
  /**
   * 以固定租约可重入锁执行任务。
   *
   * @param params 任务参数
   */
  @Override
  default void run(Map<String, String> params) {
    try {
      RedissonReentrantLockService.instance
          .fixedLease()
          .doInLock(
              DefaultConsts.LOCKABLE_REDIS_KEY_PREFIX + prefix() + key(params),
              waitTime(),
              expireTime(),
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
}
