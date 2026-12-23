package tutorials4j.toolkit.webmvc.component;

import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tutorials4j.toolkit.core.web.HandleException;

/**
 * Spring MVC 全局异常处理器，将静态资源未找到等异常转换为 {@link ProblemDetail} 响应。
 *
 * @author YunJiao Yang
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalWebmvcExceptionHandler implements HandleException {
  private final Tracer tracer;

  /**
   * 处理静态资源未找到异常，返回 404 响应。
   *
   * @param e 静态资源未找到异常
   * @return 问题详情
   */
  @ExceptionHandler(NoResourceFoundException.class)
  public ProblemDetail handleNoResourceFoundException(NoResourceFoundException e) {
    return handleException(e, HttpStatus.NOT_FOUND);
  }

  /**
   * 返回链路追踪器。
   *
   * @return 链路追踪器
   */
  @Override
  public Tracer getTrace() {
    return tracer;
  }
}
