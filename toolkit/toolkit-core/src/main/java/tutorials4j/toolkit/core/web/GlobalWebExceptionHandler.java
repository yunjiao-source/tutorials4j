package tutorials4j.toolkit.core.web;

import io.micrometer.tracing.Tracer;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tutorials4j.toolkit.core.exception.ErrorCodeException;
import tutorials4j.toolkit.core.exception.TooManyRequestException;
import tutorials4j.toolkit.core.exception.UnauthorizedException;

/**
 * 全局 Web 异常处理器。
 *
 * <p>基于 Spring {@link RestControllerAdvice} 捕获控制器抛出的异常，统一转换为 {@link ProblemDetail} 错误响应，
 * 并将错误详情写入响应属性。
 *
 * @author YunJiao Yang
 */
@Order
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalWebExceptionHandler implements HandleException {
  private final Tracer tracer;

  /**
   * 处理携带错误码的异常。
   *
   * @param e 错误码异常
   * @return 422 状态码的错误响应
   */
  @ExceptionHandler(ErrorCodeException.class)
  public ProblemDetail handleErrorCodeException(ErrorCodeException e) {
    return handleErrorCodeException(e, ErrorDetailCustomizer.EMPTY);
  }

  /**
   * 处理请求过于频繁异常。
   *
   * @param e 请求过于频繁异常
   * @return 429 状态码的错误响应
   */
  @ExceptionHandler(TooManyRequestException.class)
  public ProblemDetail handleTooManyRequestException(TooManyRequestException e) {
    return handleException(e, HttpStatus.TOO_MANY_REQUESTS);
  }

  /**
   * 处理未登录异常。
   *
   * @param e 未登录异常
   * @return 401 状态码的错误响应
   */
  @ExceptionHandler(UnauthorizedException.class)
  public ProblemDetail handleUnauthorizedException(UnauthorizedException e) {
    return handleException(e, HttpStatus.UNAUTHORIZED);
  }

  /**
   * 处理方法参数校验异常。
   *
   * @param e 约束校验异常
   * @return 400 状态码的错误响应，包含字段校验错误
   */
  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail handleConstraintViolationException(ConstraintViolationException e) {
    ProblemDetail problemDetail =
        handleException(
            e,
            HttpStatus.BAD_REQUEST,
            errorDetail -> {
              var fieldErrors =
                  e.getConstraintViolations().stream()
                      .collect(
                          Collectors.toMap(
                              violation -> violation.getPropertyPath().toString(),
                              violation ->
                                  violation.getMessage() == null ? "无效值" : violation.getMessage(),
                              (msg1, msg2) -> msg1 + "; " + msg2));
              errorDetail.setFieldErrors(fieldErrors);
            });
    problemDetail.setTitle("校验异常");
    return problemDetail;
  }

  /**
   * 处理数据绑定异常。
   *
   * @param e 数据绑定异常
   * @return 400 状态码的错误响应，包含字段校验错误
   */
  @ExceptionHandler(BindException.class)
  public ProblemDetail handleBindException(BindException e) {
    ProblemDetail problemDetail =
        handleException(
            e,
            HttpStatus.BAD_REQUEST,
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
    problemDetail.setTitle("校验异常");
    return problemDetail;
  }

  /**
   * 处理未匹配到其他处理器的异常。
   *
   * @param e 异常
   * @return 500 状态码的错误响应
   */
  @ExceptionHandler(Exception.class)
  public ProblemDetail handleException(Exception e) {
    return handleException(e, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  /**
   * 获取链路追踪器。
   *
   * @return 链路追踪器
   */
  @Override
  public Tracer getTrace() {
    return tracer;
  }
}
