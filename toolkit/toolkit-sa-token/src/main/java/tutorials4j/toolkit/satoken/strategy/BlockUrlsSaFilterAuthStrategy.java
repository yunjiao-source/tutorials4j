package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.router.SaRouter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import tutorials4j.toolkit.satoken.exception.BlockUrlException;
import tutorials4j.toolkit.satoken.util.SaTokenToolkitUtils;

/**
 * 禁止访问 URL 鉴权策略，请求路径命中禁止访问列表时抛出 {@link BlockUrlException}。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class BlockUrlsSaFilterAuthStrategy implements NamedSaFilterAuthStrategy {
  private final List<String> blockUrls;

  /**
   * 匹配禁止访问的请求路径，命中时抛出禁止访问异常。
   *
   * @param obj Sa-Token 传入的对象，未使用
   */
  @Override
  public void run(Object obj) {
    SaRouter.match(blockUrls)
        .check(
            () -> {
              throw new BlockUrlException(SaHolder.getRequest().getRequestPath());
            });
  }

  /**
   * 返回策略名称。
   *
   * @return 禁止访问 URL 策略名称
   */
  @Override
  public String getName() {
    return SaTokenToolkitUtils.BLOCK_URLS_AUTH_STRATEGY;
  }
}
