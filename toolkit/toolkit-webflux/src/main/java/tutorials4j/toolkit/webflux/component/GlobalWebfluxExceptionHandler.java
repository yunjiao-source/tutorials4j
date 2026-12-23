package tutorials4j.toolkit.webflux.component;

import io.micrometer.tracing.Tracer;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.server.ServerWebExchange;
import tutorials4j.toolkit.core.web.HandleException;

/**
 * Spring WebFlux 全局异常处理器，将静态资源未找到与请求绑定异常转换为 {@link ProblemDetail} 响应。
 *
 * @author YunJiao Yang
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalWebfluxExceptionHandler implements HandleException {
  private final Tracer tracer;

  /**
   * 处理静态资源未找到异常，返回 404 响应。
   *
   * @param e 静态资源未找到异常
   * @param exchange 当前 Web 交换上下文
   * @return 问题详情
   */
  @ExceptionHandler(NoResourceFoundException.class)
  public ProblemDetail handleNoResourceFoundException(
      NoResourceFoundException e, ServerWebExchange exchange) {
    return handleException(e, HttpStatus.NOT_FOUND);
  }

  /**
   * 处理请求参数绑定异常，返回 422 响应，并将字段错误写入错误明细。
   *
   * @param e 请求参数绑定异常
   * @param exchange 当前 Web 交换上下文
   * @return 标题为“绑定异常”的问题详情
   */
  @ExceptionHandler(WebExchangeBindException.class)
  public ProblemDetail handleWebExchangeBindException(
      WebExchangeBindException e, ServerWebExchange exchange) {
    ProblemDetail problemDetail =
        handleException(
            e,
            HttpStatus.UNPROCESSABLE_CONTENT,
            errorDetail -> {
              var fieldErrors =
                  e.getBindingResult().getFieldErrors().stream()
                      .collect(
                          Collectors.toMap(
                              FieldError::getField,
                              fieldError ->
                                  fieldError.getDefaultMessage() == null
                                      ? "无效值"
                                      : fieldError.getDefaultMessage(),
                              (msg1, msg2) -> msg1));
              errorDetail.setFieldErrors(fieldErrors);
            });
    problemDetail.setTitle("绑定异常");
    return problemDetail;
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
