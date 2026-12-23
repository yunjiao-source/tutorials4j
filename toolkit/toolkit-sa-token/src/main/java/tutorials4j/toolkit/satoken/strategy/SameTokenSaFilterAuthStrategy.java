package tutorials4j.toolkit.satoken.strategy;

import static tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils.SAME_TOKEN_AUTH_STRATEGY;

import cn.dev33.satoken.same.SaSameUtil;

/**
 * Same-Token 校验策略，用于校验当前请求携带的 Same-Token。
 *
 * @author YunJiao Yang
 */
public class SameTokenSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {

  /**
   * 校验当前请求的 Same-Token。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    SaSameUtil.checkCurrentRequestToken();
  }

  /**
   * 返回策略名称。
   *
   * @return Same-Token 校验策略名称
   */
  @Override
  public String getName() {
    return SAME_TOKEN_AUTH_STRATEGY;
  }
}
