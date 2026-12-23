package tutorials4j.toolkit.cache;

import tutorials4j.toolkit.core.exception.ErrorCode;

/**
 * 缓存模块错误码，定义命名缓存未配置、缓存管理器不存在等缓存相关异常。
 *
 * @author YunJiao Yang
 */
public enum CacheErrorCode implements ErrorCode {
  /** 指定的命名缓存未配置。 */
  NAMED_CACHE_NOT_CONFIG("命名缓存未配置"),
  /** 未找到指定类型的缓存管理器。 */
  CACHE_MANAGER_NOT_EXIST("缓存管理器不存在");

  private final String message;

  /**
   * 创建缓存错误码。
   *
   * @param message 错误描述
   */
  CacheErrorCode(String message) {
    this.message = message;
  }

  /**
   * 返回错误码，等于枚举名。
   *
   * @return 错误码
   */
  @Override
  public String getCode() {
    return name();
  }

  /**
   * 返回错误描述。
   *
   * @return 错误描述
   */
  @Override
  public String getMessage() {
    return message;
  }
}
