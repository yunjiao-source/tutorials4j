package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.stp.StpUtil;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * 登录校验鉴权策略，要求当前请求处于已登录状态。
 *
 * @author YunJiao Yang
 */
public class CheckLoginSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {

  /**
   * 校验当前请求是否已登录。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    StpUtil.checkLogin();
  }

  /**
   * 返回策略名称。
   *
   * @return 登录校验策略名称
   */
  @Override
  public String getName() {
    return SaTokenToolkitUtils.CHECK_LOGIN_AUTH_STRATEGY;
  }
}
