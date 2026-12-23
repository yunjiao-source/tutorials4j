package tutorials4j.toolkit.data.exception;

import tutorials4j.toolkit.core.exception.ErrorCode;

/**
 * 数据访问相关的错误码枚举。
 *
 * @author YunJiao Yang
 */
public enum DataErrorCode implements ErrorCode {
  /** 保留数据，不允许删除。 */
  RESERVED_DATA_CAN_NOT_REMOVE("保留数据，不能删除"),
  /** 按主键查询实体时实体不存在。 */
  FIND_ENTITY_NOT_EXISTS("查询实体不存在"),
  ;

  private final String message;

  /**
   * 创建错误码。
   *
   * @param message 错误提示信息
   */
  DataErrorCode(String message) {
    this.message = message;
  }

  /**
   * 获取错误码编码，直接使用枚举名称。
   *
   * @return 错误码编码
   */
  @Override
  public String getCode() {
    return name();
  }

  /**
   * 获取错误提示信息。
   *
   * @return 错误提示信息
   */
  @Override
  public String getMessage() {
    return message;
  }
}
