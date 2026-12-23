package tutorials4j.toolkit.satoken.func;

import cn.dev33.satoken.fun.SaParamFunction;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * 带名称的 Sa-Token 参数函数，便于按配置中的名称筛选和组合参数函数。
 *
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface NamedSaParamFunction extends SaParamFunction<Object> {

  /**
   * 返回参数函数名称，默认返回登录校验参数函数名称。
   *
   * @return 参数函数名称
   */
  default String getName() {
    return SaTokenToolkitUtils.CHECK_LOGIN_PARAM_FUNCTION;
  }
}
