package tutorials4j.toolkit.cache.redis.lock;

import cn.hutool.core.util.IdUtil;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import tutorials4j.toolkit.cache.redis.script.RedisScriptExecutor;
import tutorials4j.toolkit.core.concurrent.ScheduledThreadPoolExecutorHolder;
import tutorials4j.toolkit.core.exception.CommonErrorCode;
import tutorials4j.toolkit.core.function.ThrowingCallable;

/**
 * Redis 分布式锁服务，提供固定租约与自动续期两种加锁执行方式。
 *
 * @author YunJiao Yang
 */
@Slf4j
@RequiredArgsConstructor
public class RedisLockService {
  /** 全局共享的锁服务单例。 */
  public static final RedisLockService instance = new RedisLockService();

  @Setter private RedisScriptExecutor redisScriptExecutor;
  private volatile FixedLease fixedLease;
  private volatile AutoRenewal autoRenewal;

  /**
   * 获取固定租约锁执行器，首次访问时懒加载。
   *
   * @return 固定租约锁执行器
   */
  public FixedLease fixedLease() {
    if (fixedLease == null) {
      synchronized (this) {
        if (fixedLease == null) {
          fixedLease = new FixedLease(redisScriptExecutor);
        }
      }
    }
    return fixedLease;
  }

  /**
   * 获取自动续期锁执行器，首次访问时懒加载。
   *
   * @return 自动续期锁执行器
   */
  public AutoRenewal autoRenewal() {
    if (autoRenewal == null) {
      synchronized (this) {
        if (autoRenewal == null) {
          autoRenewal = new AutoRenewal(redisScriptExecutor);
        }
      }
    }
    return autoRenewal;
  }

  /** 固定租约锁执行器，获取锁后按指定过期时间持有，不自动续期。 */
  @RequiredArgsConstructor
  public class FixedLease {
    private final RedisScriptExecutor redisScriptExecutor;

    private String lock(String lockKey, Duration expireTime) {
      String lockId = IdUtil.fastSimpleUUID();

      boolean lockAcquired =
          redisScriptExecutor.setIfAbsent(lockKey, lockId, expireTime.toMillis());

      if (lockAcquired) {
        return lockId;
      }

      return null;
    }

    /**
     * 在固定租约锁保护下执行任务，任务结束后释放锁。
     *
     * @param lockKey 锁键
     * @param expireTime 锁过期时间
     * @param task 待执行任务
     * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 获取锁失败时
     */
    public void doInLock(String lockKey, Duration expireTime, Runnable task) {
      String lockId = null;
      try {
        lockId = lock(lockKey, expireTime);
        if (lockId == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL
              .throwed()
              .param("lockKey", lockKey)
              .param("expireTime", expireTime);
        }
        // 执行业务逻辑
        task.run();
      } finally {
        unlock(lockKey, lockId);
      }
    }

    /**
     * 在固定租约锁保护下执行带返回值的任务，任务结束后释放锁。
     *
     * @param <T> 返回值类型
     * @param lockKey 锁键
     * @param expireTime 锁过期时间
     * @param task 待执行任务
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 获取锁失败时
     */
    public <T> T doInLock(String lockKey, Duration expireTime, ThrowingCallable<T> task)
        throws Throwable {
      String lockId = null;
      try {
        lockId = lock(lockKey, expireTime);
        if (lockId == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL
              .throwed()
              .param("lockKey", lockKey)
              .param("expireTime", expireTime);
        }
        // 执行业务逻辑
        return task.call();
      } finally {
        unlock(lockKey, lockId);
      }
    }
  }

  /** 自动续期锁执行器，持锁期间后台定时续期，任务结束后释放锁。 */
  @RequiredArgsConstructor
  public class AutoRenewal {

    /** 锁的默认过期时间。 */
    private static final Duration DEFAULT_EXPIRE_TIME = Duration.ofSeconds(30);

    /** 锁的默认续期周期。 */
    private static final Duration DEFAULT_RENEWAL_PERIOD_TIME = Duration.ofSeconds(9);

    private final RedisScriptExecutor redisScriptExecutor;

    private final Map<String, ScheduledFuture<?>> renewalTasks = new ConcurrentHashMap<>();

    private String lock(String lockKey) {
      String lockId = IdUtil.fastSimpleUUID();

      boolean lockAcquired =
          redisScriptExecutor.setIfAbsent(lockKey, lockId, DEFAULT_EXPIRE_TIME.toMillis());

      if (lockAcquired) {
        renewalLockTask(lockKey, lockId);
        return lockId;
      }

      return null;
    }

    private void renewalLockTask(String lockKey, String lockId) {
      ScheduledFuture<?> future =
          ScheduledThreadPoolExecutorHolder.instance
              .getExecutor()
              .scheduleAtFixedRate(
                  () -> {
                    boolean renewed =
                        redisScriptExecutor.checkAndResetExpire(
                            lockKey, lockId, DEFAULT_EXPIRE_TIME.toMillis());
                    if (!renewed) {
                      // 续期失败（锁已丢失），取消任务
                      cancelLockTask(lockKey);
                    }
                  },
                  DEFAULT_RENEWAL_PERIOD_TIME.toMillis(),
                  DEFAULT_RENEWAL_PERIOD_TIME.toMillis(),
                  TimeUnit.MILLISECONDS);
      renewalTasks.put(lockKey, future);
    }

    private void cancelLockTask(String lockKey) {
      ScheduledFuture<?> task = renewalTasks.remove(lockKey);
      if (task != null) task.cancel(true);
    }

    /**
     * 在自动续期锁保护下执行任务，任务结束后取消续期并释放锁。
     *
     * @param lockKey 锁键
     * @param task 待执行任务
     * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 获取锁失败时
     */
    public void doInLock(String lockKey, Runnable task) {
      String lockId = null;
      try {
        lockId = lock(lockKey);
        if (lockId == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL.throwed().param("lockKey", lockKey);
        }
        // 执行业务逻辑
        task.run();
      } finally {
        cancelLockTask(lockKey);
        unlock(lockKey, lockId);
      }
    }

    /**
     * 在自动续期锁保护下执行带返回值的任务，任务结束后取消续期并释放锁。
     *
     * @param <T> 返回值类型
     * @param lockKey 锁键
     * @param task 待执行任务
     * @return 任务返回值
     * @throws Throwable 任务执行异常
     * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 获取锁失败时
     */
    public <T> T doInLock(String lockKey, ThrowingCallable<T> task) throws Throwable {
      String lockId = null;
      try {
        lockId = lock(lockKey);
        if (lockId == null) {
          throw CommonErrorCode.ACQUIRE_LOCK_FAIL.throwed().param("lockKey", lockKey);
        }
        // 执行业务逻辑
        return task.call();
      } finally {
        cancelLockTask(lockKey);
        unlock(lockKey, lockId);
      }
    }
  }

  private void unlock(String lockKey, String lockId) {
    if (lockId == null) {
      return;
    }

    boolean unlocked = redisScriptExecutor.deleteIfSame(lockKey, lockId);
    if (!unlocked && log.isDebugEnabled()) {
      log.debug("释放分布式锁不存在，可能因为已过期，lockKey={}", lockKey);
    }
  }
}
