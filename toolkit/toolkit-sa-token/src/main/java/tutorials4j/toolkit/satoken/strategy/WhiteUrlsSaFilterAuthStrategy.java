package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.router.SaRouter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * 白名单 URL 放行策略，请求路径命中白名单时停止后续鉴权。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class WhiteUrlsSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {
  private final List<String> whiteUrls;

  /**
   * 匹配白名单路径并停止后续鉴权。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    SaRouter.match(whiteUrls).stop();
  }

  /**
   * 返回策略名称。
   *
   * @return 白名单 URL 放行策略名称
   */
  public String getName() {
    return SaTokenToolkitUtils.WHITE_URL_AUTH_STRATEGY;
  }
}
