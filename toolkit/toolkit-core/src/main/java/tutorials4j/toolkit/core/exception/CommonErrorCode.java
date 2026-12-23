package tutorials4j.toolkit.core.exception;

/**
 * 通用错误码枚举。
 *
 * <p>定义系统异常与锁操作相关的错误码，错误码取枚举名，错误消息取枚举构造参数。
 *
 * @author YunJiao Yang
 */
public enum CommonErrorCode implements ErrorCode {
  /** 系统异常 */
  SYSTEM_EXCEPTION("系统异常"),
  /** 释放锁失败 */
  LOCK_RELEASE_FAIL("释放锁失败"),
  /** 获取锁失败 */
  ACQUIRE_LOCK_FAIL("获取锁失败");

  private final String message;

  /**
   * 构造通用错误码。
   *
   * @param message 错误消息
   */
  CommonErrorCode(String message) {
    this.message = message;
  }

  /**
   * 获取错误码，取枚举名称。
   *
   * @return 错误码
   */
  @Override
  public String getCode() {
    return name();
  }

  /**
   * 获取错误消息。
   *
   * @return 错误消息
   */
  @Override
  public String getMessage() {
    return message;
  }
}
