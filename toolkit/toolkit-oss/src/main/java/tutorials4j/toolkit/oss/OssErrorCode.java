package tutorials4j.toolkit.oss;

import tutorials4j.toolkit.core.exception.ErrorCode;

/**
 * TODO
 *
 * @author YunJiao Yang
 */
public enum OssErrorCode implements ErrorCode {
  FILE_UPLOAD_OSS_FAIL("文件上传失败"),
  ;

  private final String message;

  OssErrorCode(String message) {
    this.message = message;
  }

  @Override
  public String getCode() {
    return name();
  }

  @Override
  public String getMessage() {
    return message;
  }
}
