package tutorials4j.feature.upms.exception;

import tutorials4j.toolkit.core.exception.ErrorCode;

/**
 * UPMS 功能模块错误码，覆盖登录失败、组织、角色、权限、认证及客户端等场景。
 *
 * @author YunJiao Yang
 */
public enum UpmsFeatureErrorCode implements ErrorCode {
  /** 登录失败次数过多 */
  TOO_MANY_LOGIN_FAIL("频繁登录失败，请稍后重试"),
  /** 用户信息校验失败 */
  USER_VALIDATE_FAIL("用户信息校验失败"),

  /** 组织存在下级组织，禁止删除 */
  ORGANIZE_HAS_CHILDREN_REMOVE_FAIL("组织存在下级组织, 删除失败"),

  /** 角色不存在 */
  ROLE_NOT_FOUND("角色不存在"),

  /** 权限不存在 */
  PERMISSION_NOT_FOUND("权限不存在"),

  /** 账户不存在 */
  ACCOUNT_NOT_FOUND("账户不存在"),

  /** 认证失败 */
  AUTH_FAIL("认证失败"),

  /** 客户端已禁用 */
  CLIENT_DISABLED("客户端已禁用"),
  /** 客户端不存在 */
  CLIENT_NOT_FOUND("客户端不存在"),
  /** 创建 openid 时数据校验失败 */
  OPEN_ID_CREATE_FAIL("openid创建时数据校验异常"),
  /** 创建 unionid 时数据校验失败 */
  UNION_ID_CREATE_FAIL("unionid创建时数据校验异常"),
  ;

  /** 错误描述信息 */
  private final String message;

  /**
   * 构造错误码。
   *
   * @param message 错误描述信息
   */
  UpmsFeatureErrorCode(String message) {
    this.message = message;
  }

  /**
   * 获取错误码编码，即枚举常量名称。
   *
   * @return 错误码编码
   */
  @Override
  public String getCode() {
    return name();
  }

  /**
   * 获取错误描述信息。
   *
   * @return 错误描述信息
   */
  @Override
  public String getMessage() {
    return message;
  }
}
