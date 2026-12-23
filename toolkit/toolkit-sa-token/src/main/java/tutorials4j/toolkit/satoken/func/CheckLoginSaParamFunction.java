package tutorials4j.toolkit.satoken.func;

import cn.dev33.satoken.stp.StpUtil;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * 登录校验参数函数，执行 Sa-Token 的登录状态校验，名称为登录校验函数默认名称。
 *
 * @author YunJiao Yang
 */
public class CheckLoginSaParamFunction implements NamedSaParamFunction {

  /**
   * 校验当前请求是否已登录。
   *
   * @param r Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object r) {
    StpUtil.checkLogin();
  }

  /**
   * 返回参数函数名称。
   *
   * @return 登录校验参数函数名称
   */
  @Override
  public String getName() {
    return SaTokenToolkitUtils.CHECK_LOGIN_PARAM_FUNCTION;
  }
}
