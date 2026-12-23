package tutorials4j.toolkit.oss;

import tutorials4j.toolkit.core.exception.ErrorCode;

/**
 * OSS 相关业务错误码。
 *
 * @author YunJiao Yang
 */
public enum OssErrorCode implements ErrorCode {
  /** 文件上传到对象存储失败 */
  FILE_UPLOAD_OSS_FAIL("文件上传失败"),
  ;

  private final String message;

  /**
   * 创建错误码。
   *
   * @param message 错误描述
   */
  OssErrorCode(String message) {
    this.message = message;
  }

  /**
   * 返回错误码名称。
   *
   * @return 枚举常量名称作为错误码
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
