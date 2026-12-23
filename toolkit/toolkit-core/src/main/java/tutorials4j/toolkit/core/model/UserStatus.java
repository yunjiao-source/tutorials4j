package tutorials4j.toolkit.core.model;

/**
 * 用户状态枚举。
 *
 * @author YunJiao Yang
 */
public enum UserStatus {
  /** 正常（激活） */
  active,
  /** 已禁用 */
  disabled,
  /** 已锁定 */
  locked,

  /** 已过期 */
  expired
}
