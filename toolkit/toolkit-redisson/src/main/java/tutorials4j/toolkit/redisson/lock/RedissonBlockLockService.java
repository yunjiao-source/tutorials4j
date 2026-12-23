package tutorials4j.toolkit.redisson.lock;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import tutorials4j.toolkit.core.function.ThrowingCallable;

/**
 * 阻塞式 Redisson 分布式锁服务，提供固定租约与看门狗自动续期两种加锁方式。
 *
 * @author YunJiao Yang
 */
@Slf4j
@RequiredArgsConstructor
public class RedissonBlockLockService {
  /** 全局共享的锁服务实例，由自动装配注入 {@link RedissonClient}。 */
  public static final RedissonBlockLockService instance = new RedissonBlockLockService();

  @Setter private RedissonClient redissonClient;
  private volatile FixedLease fixedLease;
  private volatile AutoRenewal autoRenewal;

  /**
   * 获取固定租约加锁入口，首次访问时延迟创建。
   *
   * @return 固定租约加锁对象
   */
  public FixedLease fixedLease() {
    if (fixedLease == null) {
      synchronized (this) {
        if (fixedLease == null) {
          fixedLease = new FixedLease(redissonClient);
        }
      }
    }
    return fixedLease;
  }

  /**
   * 获取看门狗自动续期加锁入口，首次访问时延迟创建。
   *
   * @return 自动续期加锁对象
   */
  public AutoRenewal autoRenewal() {
    if (autoRenewal == null) {
      synchronized (this) {
        if (autoRenewal == null) {
          autoRenewal = new AutoRenewal(redissonClient);
        }
      }
    }
    return autoRenewal;
  }

  /** 固定租约加锁入口：按指定过期时间阻塞获取锁，任务结束后释放锁。 */
  @RequiredArgsConstructor
  public class FixedLease {
    private final RedissonClient redissonClient;

    private RLock lock(String lockKey, Duration expireTime) {
      RLock lock = redissonClient.getLock(lockKey);
      lock.lock(expireTime.toMillis(), TimeUnit.MILLISECONDS);
      return lock;
    }

    /**
     * 在固定租约锁内执行带返回值的任务。
     *
     * @param lockKey 锁 key
     * @param expireTime 锁的过期时间
     * @param task 待执行任务
     * @param <T> 返回值类型
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     */
    public <T> T doInLock(String lockKey, Duration expireTime, ThrowingCallable<T> task)
        throws Throwable {
      RLock lock = null;
      try {
        lock = lock(lockKey, expireTime);
        return task.call();
      } finally {
        unlock(lock);
      }
    }

    /**
     * 在固定租约锁内执行任务。
     *
     * @param lockKey 锁 key
     * @param expireTime 锁的过期时间
     * @param task 待执行任务
     */
    public void doInLock(String lockKey, Duration expireTime, Runnable task) {
      RLock lock = null;
      try {
        lock = lock(lockKey, expireTime);
        task.run();
      } finally {
        unlock(lock);
      }
    }
  }

  /** 看门狗自动续期加锁入口：不指定租期获取锁，由 Redisson 自动续期，任务结束后释放锁。 */
  @RequiredArgsConstructor
  public class AutoRenewal {
    private final RedissonClient redissonClient;

    private RLock lock(String lockKey) {
      RLock lock = redissonClient.getLock(lockKey);
      lock.lock();
      return lock;
    }

    /**
     * 在自动续期锁内执行带返回值的任务。
     *
     * @param lockKey 锁 key
     * @param task 待执行任务
     * @param <T> 返回值类型
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     */
    public <T> T doInLock(String lockKey, ThrowingCallable<T> task) throws Throwable {
      RLock lock = null;
      try {
        lock = lock(lockKey);
        return task.call();
      } finally {
        unlock(lock);
      }
    }

    /**
     * 在自动续期锁内执行任务。
     *
     * @param lockKey 锁 key
     * @param task 待执行任务
     */
    public void doInLock(String lockKey, Runnable task) {
      RLock lock = null;
      try {
        lock = lock(lockKey);
        task.run();
      } finally {
        unlock(lock);
      }
    }
  }

  private void unlock(RLock lock) {
    if (lock == null) return;
    try {
      if (lock.isHeldByCurrentThread() && lock.isLocked()) {
        lock.unlock();
      }
    } catch (Exception e) {
      // 记录日志，不抛出异常，避免解锁失败会吞掉业务异常
      log.error("释放锁失败", e);
    }
  }
}
