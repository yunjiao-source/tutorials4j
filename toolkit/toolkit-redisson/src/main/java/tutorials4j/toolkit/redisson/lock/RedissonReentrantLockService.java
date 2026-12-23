package tutorials4j.toolkit.redisson.lock;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import tutorials4j.toolkit.core.exception.CommonErrorCode;
import tutorials4j.toolkit.core.function.ThrowingCallable;

/**
 * 可重入 Redisson 分布式锁服务，提供带等待时间的固定租约与看门狗自动续期两种加锁方式。
 *
 * @author YunJiao Yang
 */
@Slf4j
@RequiredArgsConstructor
public class RedissonReentrantLockService {
  /** 全局共享的锁服务实例，由自动装配注入 {@link RedissonClient}。 */
  public static final RedissonReentrantLockService instance = new RedissonReentrantLockService();

  /** 未显式指定等待时间时使用的默认等待秒数。 */
  public static final int WAIT_SECONDS = 3;

  private static final Duration WAIT_TIME = Duration.ofSeconds(WAIT_SECONDS);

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

  /** 固定租约加锁入口：在等待时间内尝试获取带过期时间的锁，获取失败时抛出业务异常，任务结束后释放锁。 */
  @RequiredArgsConstructor
  public class FixedLease {
    private final RedissonClient redissonClient;

    private RLock tryLock(String lockKey, Duration waitTime, Duration expireTime)
        throws InterruptedException {
      RLock lock = redissonClient.getLock(lockKey);
      boolean success =
          lock.tryLock(waitTime.toMillis(), expireTime.toMillis(), TimeUnit.MILLISECONDS);
      if (success) {
        return lock;
      }

      return null;
    }

    /**
     * 在固定租约锁内执行带返回值的任务。
     *
     * @param lockKey 锁 key
     * @param waitTime 获取锁的最长等待时间
     * @param expireTime 锁的过期时间
     * @param task 待执行任务
     * @param <T> 返回值类型
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     */
    public <T> T doInLock(
        String lockKey, Duration waitTime, Duration expireTime, ThrowingCallable<T> task)
        throws Throwable {
      RLock lock = null;
      try {
        lock = tryLock(lockKey, waitTime, expireTime);
        if (lock == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL
              .throwed()
              .param("lockKey", lockKey)
              .param("waitTime", waitTime)
              .param("expireTime", expireTime);
        }
        return task.call();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw CommonErrorCode.SYSTEM_EXCEPTION.throwed(e);
      } finally {
        unlock(lock);
      }
    }

    /**
     * 在固定租约锁内执行任务。
     *
     * @param lockKey 锁 key
     * @param waitTime 获取锁的最长等待时间
     * @param expireTime 锁的过期时间
     * @param task 待执行任务
     */
    public void doInLock(String lockKey, Duration waitTime, Duration expireTime, Runnable task) {
      RLock lock = null;
      try {
        lock = tryLock(lockKey, waitTime, expireTime);
        if (lock == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL
              .throwed()
              .param("lockKey", lockKey)
              .param("waitTime", waitTime)
              .param("expireTime", expireTime);
        }
        task.run();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw CommonErrorCode.SYSTEM_EXCEPTION.throwed(e);
      } finally {
        unlock(lock);
      }
    }

    /**
     * 使用默认等待时间在固定租约锁内执行带返回值的任务。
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
      return doInLock(lockKey, WAIT_TIME, expireTime, task);
    }

    /**
     * 使用默认等待时间在固定租约锁内执行任务。
     *
     * @param lockKey 锁 key
     * @param expireTime 锁的过期时间
     * @param task 待执行任务
     */
    public void doInLock(String lockKey, Duration expireTime, Runnable task) {
      doInLock(lockKey, WAIT_TIME, expireTime, task);
    }
  }

  /** 看门狗自动续期加锁入口：在等待时间内尝试获取不指定租期的锁，获取失败时抛出业务异常，任务结束后释放锁。 */
  @RequiredArgsConstructor
  public class AutoRenewal {
    private final RedissonClient redissonClient;

    private RLock tryLock(String lockKey, Duration waitTime) throws InterruptedException {
      RLock lock = redissonClient.getLock(lockKey);
      boolean success = lock.tryLock(waitTime.toMillis(), TimeUnit.MILLISECONDS);
      if (success) {
        return lock;
      }

      return null;
    }

    /**
     * 在自动续期锁内执行带返回值的任务。
     *
     * @param lockKey 锁 key
     * @param waitTime 获取锁的最长等待时间
     * @param task 待执行任务
     * @param <T> 返回值类型
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     */
    public <T> T doInLock(String lockKey, Duration waitTime, ThrowingCallable<T> task)
        throws Throwable {
      RLock lock = null;
      try {
        lock = tryLock(lockKey, waitTime);
        if (lock == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL
              .throwed()
              .param("lockKey", lockKey)
              .param("waitTime", waitTime);
        }
        return task.call();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw CommonErrorCode.SYSTEM_EXCEPTION.throwed(e);
      } finally {
        unlock(lock);
      }
    }

    /**
     * 在自动续期锁内执行任务。
     *
     * @param lockKey 锁 key
     * @param waitTime 获取锁的最长等待时间
     * @param task 待执行任务
     */
    public void doInLock(String lockKey, Duration waitTime, Runnable task) {
      RLock lock = null;
      try {
        lock = tryLock(lockKey, waitTime);
        if (lock == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL
              .throwed()
              .param("lockKey", lockKey)
              .param("waitTime", waitTime);
        }
        task.run();
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw CommonErrorCode.SYSTEM_EXCEPTION.throwed(e);
      } finally {
        unlock(lock);
      }
    }

    /**
     * 使用默认等待时间在自动续期锁内执行带返回值的任务。
     *
     * @param lockKey 锁 key
     * @param task 待执行任务
     * @param <T> 返回值类型
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     */
    public <T> T doInLock(String lockKey, ThrowingCallable<T> task) throws Throwable {
      return doInLock(lockKey, WAIT_TIME, task);
    }

    /**
     * 使用默认等待时间在自动续期锁内执行任务。
     *
     * @param lockKey 锁 key
     * @param task 待执行任务
     */
    public void doInLock(String lockKey, Runnable task) {
      doInLock(lockKey, WAIT_TIME, task);
    }
  }
}
