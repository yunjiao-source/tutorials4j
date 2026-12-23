package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.filter.SaFilterAuthStrategy;

/**
 * 带名称的 Sa-Token 过滤器鉴权策略，便于按配置中的名称筛选和组合鉴权策略。
 *
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface NamedSaFilterAuthStrategy extends SaFilterAuthStrategy {

  /**
   * 返回策略名称，默认返回空字符串。
   *
   * @return 策略名称
   */
  default String getName() {
    return "";
  }
}
