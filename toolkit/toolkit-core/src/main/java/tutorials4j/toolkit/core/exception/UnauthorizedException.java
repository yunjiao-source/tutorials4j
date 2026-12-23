package tutorials4j.toolkit.core.exception;

/**
 * 未登录（未认证）异常。
 *
 * <p>通常在请求缺少有效身份凭证时抛出，对应 HTTP 401 状态码。
 *
 * @author YunJiao Yang
 */
public class UnauthorizedException extends BaseRuntimeException {

  /** 构造未登录异常，消息为“未登录系统”。 */
  public UnauthorizedException() {
    super("未登录系统");
  }
}
