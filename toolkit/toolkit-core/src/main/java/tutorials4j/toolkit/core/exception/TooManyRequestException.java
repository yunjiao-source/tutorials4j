package tutorials4j.toolkit.core.exception;

/**
 * 请求过于频繁异常。
 *
 * <p>通常在触发限流时抛出，对应 HTTP 429 状态码。
 *
 * @author YunJiao Yang
 */
public class TooManyRequestException extends BaseRuntimeException {

  /** 构造请求过于频繁异常，消息为“请求过于频繁, 请稍后重试”。 */
  public TooManyRequestException() {
    super("请求过于频繁, 请稍后重试");
  }
}
