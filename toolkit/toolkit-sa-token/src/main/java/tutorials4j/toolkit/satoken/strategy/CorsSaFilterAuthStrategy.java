package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaResponse;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * CORS 前置策略，为响应写入允许跨域访问的响应头。
 *
 * @author YunJiao Yang
 */
public class CorsSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {

  /**
   * 写入 CORS 响应头。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    SaResponse response = SaHolder.getResponse();
    response
        .setHeader("Access-Control-Allow-Origin", "*")
        .setHeader("Access-Control-Allow-Methods", "*")
        .setHeader("Access-Control-Allow-Headers", "*")
        .setHeader("Access-Control-Max-Age", "3600");
  }

  /**
   * 返回策略名称。
   *
   * @return CORS 策略名称
   */
  @Override
  public String getName() {
    return SaTokenToolkitUtils.CORS_AUTH_STRATEGY;
  }
}
