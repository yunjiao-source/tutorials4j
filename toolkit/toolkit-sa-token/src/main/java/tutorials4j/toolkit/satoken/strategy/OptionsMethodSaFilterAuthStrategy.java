package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * OPTIONS 请求放行策略，匹配 OPTIONS 请求时直接返回以放行预检请求。
 *
 * @author YunJiao Yang
 */
public class OptionsMethodSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {

  /**
   * 匹配 OPTIONS 请求并直接返回。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    SaRouter.match(SaHttpMethod.OPTIONS).back();
  }

  /**
   * 返回策略名称。
   *
   * @return OPTIONS 请求放行策略名称
   */
  @Override
  public String getName() {
    return SaTokenToolkitUtils.OPTIONS_METHOD_AUTH_STRATEGY;
  }
}
