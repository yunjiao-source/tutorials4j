package tutorials4j.toolkit.satoken.exception;

import cn.dev33.satoken.exception.SaTokenException;

/**
 * 访问被禁止 URL 时抛出的异常，异常消息中包含被禁止的请求路径。
 *
 * @author YunJiao Yang
 */
public class BlockUrlException extends SaTokenException {
  /** 异常提示语 */
  public static final String BE_MESSAGE = "禁止访问:";

  /**
   * 创建禁止访问异常。
   *
   * @param url 被禁止访问的请求路径
   */
  public BlockUrlException(String url) {
    super(BE_MESSAGE + url);
  }
}
