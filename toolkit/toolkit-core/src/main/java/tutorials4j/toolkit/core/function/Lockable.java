package tutorials4j.toolkit.core.function;

import java.time.Duration;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import tutorials4j.toolkit.core.exception.CommonErrorCode;
import tutorials4j.toolkit.core.exception.ErrorCode;
import tutorials4j.toolkit.core.exception.ErrorCodeException;

/**
 * 可加锁执行的业务接口。
 *
 * <p>由业务方提供锁键、等待时间与过期时间，框架据此完成加锁操作， 并通过默认的异常处理策略统一记录加锁执行过程中的异常。
 *
 * @author YunJiao Yang
 */
public interface Lockable {
  /**
   * 锁键前缀，默认无前缀。
   *
   * @return 锁键前缀
   */
  default String prefix() {
    return "";
  }
  ;

  /**
   * 根据参数生成锁键。
   *
   * @param params 业务参数
   * @return 锁键
   */
  String key(Map<String, String> params);

  /**
   * 获取锁的最大等待时间。
   *
   * @return 等待时间
   */
  Duration waitTime();

  /**
   * 获取锁的过期时间。
   *
   * @return 过期时间
   */
  Duration expireTime();

  /**
   * 处理加锁执行过程中的异常。
   *
   * <p>获取锁失败时静默忽略，其他异常记录错误日志且不向外抛出。
   *
   * @param exception 加锁执行过程中捕获的异常
   */
  default void handleException(Exception exception) {
    if (exception instanceof ErrorCodeException ece) {
      ErrorCode errorCode = ece.getErrorCode();
      if (CommonErrorCode.ACQUIRE_LOCK_FAIL.equals(errorCode)) {
        return;
      }
    }

    LogHolder.log.error("加锁执行时异常", exception);
  }

  /** 日志持有者，用于在接口中提供日志记录能力。 */
  @Slf4j
  final class LogHolder {}
}
