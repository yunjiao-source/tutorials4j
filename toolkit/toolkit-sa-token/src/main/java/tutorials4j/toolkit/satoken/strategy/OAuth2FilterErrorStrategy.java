package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.oauth2.exception.SaOAuth2AccessTokenException;
import cn.dev33.satoken.oauth2.exception.SaOAuth2Exception;
import io.micrometer.tracing.Tracer;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 支持 Sa-Token OAuth2 异常的过滤器异常策略，访问令牌异常时返回未授权状态。
 *
 * @author YunJiao Yang
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class OAuth2FilterErrorStrategy extends CommonFilterErrorStrategy {

  /**
   * 创建 OAuth2 过滤器异常策略。
   *
   * @param tracer 链路追踪器
   */
  public OAuth2FilterErrorStrategy(Tracer tracer) {
    super(tracer);
  }

  /**
   * 处理异常，访问令牌异常时返回未授权状态，其余交由父类处理。
   *
   * @param t 待处理的异常
   * @return 问题详情
   */
  @Override
  protected ProblemDetail handleThrowable(Throwable t) {
    if (t instanceof SaOAuth2Exception saOAuth2Exception) {
      if (t instanceof SaOAuth2AccessTokenException) {
        return createProblemDetail(saOAuth2Exception, HttpStatus.UNAUTHORIZED, "登录已失效，请重新登录");
      }
    }
    return super.handleThrowable(t);
  }
}
