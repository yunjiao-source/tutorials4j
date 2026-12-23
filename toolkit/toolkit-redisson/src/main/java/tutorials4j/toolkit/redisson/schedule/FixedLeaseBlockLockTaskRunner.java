package tutorials4j.toolkit.redisson.schedule;

import java.time.Duration;
import java.util.Map;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.function.Lockable;
import tutorials4j.toolkit.core.function.TaskRunner;
import tutorials4j.toolkit.redisson.lock.RedissonBlockLockService;

/**
 * 固定租约阻塞锁任务运行器，按锁 key 与过期时间阻塞加锁后执行任务，异常交由 {@link Lockable#handleException(Exception)} 处理。
 *
 * @author YunJiao Yang
 */
public interface FixedLeaseBlockLockTaskRunner extends TaskRunner, Lockable {
  /**
   * 以固定租约阻塞锁执行任务。
   *
   * @param params 任务参数
   */
  @Override
  default void run(Map<String, String> params) {
    try {
      RedissonBlockLockService.instance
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
   * 在锁内执行的任务逻辑。
   *
   * @param params 任务参数
   */
  void doRun(Map<String, String> params);

  /**
   * 固定租约阻塞锁不需要等待时间。
   *
   * @return 始终返回 {@code null}
   */
  @Override
  default Duration waitTime() {
    // 不需要设置
    return null;
  }
}
