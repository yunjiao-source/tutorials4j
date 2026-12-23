package tutorials4j.feature.core.model;

/**
 * 认证结果状态，标识一次认证操作的结果。
 *
 * @author Yun Jiao
 */
public enum AuthStatus {
  /** 退出登录 */
  logout,
  /** 认证成功 */
  success,
  /** 认证失败 */
  fail
}
