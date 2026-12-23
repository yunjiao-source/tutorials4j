package tutorials4j.toolkit.core.web;

import org.springframework.http.HttpStatus;

/**
 * 错误分类。
 *
 * <p>根据 HTTP 状态码系列将异常划分为系统端异常、客户端异常与其他异常， 用于决定错误响应标题、是否记录堆栈以及日志级别。
 *
 * @author YunJiao Yang
 */
public enum ErrorCategory {
  /** 系统端异常（5xx） */
  SERVER("系统端异常", true),
  /** 客户端异常（4xx） */
  CLIENT("客户端异常", false),
  /** 其他异常（非 4xx/5xx） */
  OTHER("其他异常", false);

  /** 错误标题 */
  final String title;

  /** 是否属于服务端异常 */
  final boolean serverSide;

  /**
   * 构造错误分类。
   *
   * @param title 错误标题
   * @param serverSide 是否为服务端异常
   */
  ErrorCategory(String title, boolean serverSide) {
    this.title = title;
    this.serverSide = serverSide;
  }

  /**
   * 根据 HTTP 状态码系列获取错误分类。
   *
   * @param series HTTP 状态码系列
   * @return 对应的错误分类
   */
  static ErrorCategory of(HttpStatus.Series series) {
    return switch (series) {
      case SERVER_ERROR -> SERVER;
      case CLIENT_ERROR -> CLIENT;
      default -> OTHER;
    };
  }
}
