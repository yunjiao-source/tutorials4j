package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * 鉴权日志策略，在鉴权开始时输出当前请求路径的调试日志。
 *
 * @author YunJiao Yang
 */
public class LoggingSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {

  /**
   * 输出当前请求路径的调试日志。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    SaManager.getLog().debug("开始认证，path={}", SaHolder.getRequest().getRequestPath());
  }

  /**
   * 返回策略名称。
   *
   * @return 鉴权日志策略名称
   */
  @Override
  public String getName() {
    return SaTokenToolkitUtils.LOGGING_AUTH_STRATEGY;
  }
}
