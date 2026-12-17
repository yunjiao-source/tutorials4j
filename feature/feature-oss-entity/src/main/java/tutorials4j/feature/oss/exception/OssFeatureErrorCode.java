package tutorials4j.feature.oss.exception;

import tutorials4j.toolkit.core.exception.ErrorCode;

/**
 * TODO
 *
 * @author YunJiao Yang
 */
public enum OssFeatureErrorCode implements ErrorCode {
  FILE_UPLOAD_OSS_FAIL("文件上传失败"),
  ;

  private final String message;

  OssFeatureErrorCode(String message) {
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
