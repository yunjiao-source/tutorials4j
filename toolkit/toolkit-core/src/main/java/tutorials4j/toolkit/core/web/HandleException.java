package tutorials4j.toolkit.core.web;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import tutorials4j.toolkit.core.exception.ErrorCodeException;
import tutorials4j.toolkit.core.exception.ErrorDetail;

/**
 * 异常处理接口。
 *
 * <p>提供将异常统一转换为 {@link ProblemDetail} 错误响应的默认实现， 包括补充错误详情、写入堆栈、记录日志以及设置响应标题。
 *
 * @author YunJiao Yang
 */
public interface HandleException {

  /**
   * 处理携带错误码的异常。
   *
   * @param e 错误码异常
   * @param customizer 错误详情定制器
   * @return 422 状态码的错误响应
   */
  default ProblemDetail handleErrorCodeException(
      ErrorCodeException e, ErrorDetailCustomizer customizer) {
    HttpStatus defaultHttpStatus = HttpStatus.UNPROCESSABLE_CONTENT;
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(defaultHttpStatus, e.getMessage());

    ErrorDetail errorDetail = e.getErrorDetail().setTraceId(getTraceId());
    customizer.customize(errorDetail);
    resolveException(e, pd, errorDetail, defaultHttpStatus);
    return pd;
  }

  /**
   * 按指定状态码处理异常。
   *
   * @param t 异常
   * @param status 响应状态码
   * @return 错误响应
   */
  default ProblemDetail handleException(Throwable t, HttpStatus status) {
    return handleException(t, status, ErrorDetailCustomizer.EMPTY);
  }

  /**
   * 按指定状态码处理异常，并允许定制错误详情。
   *
   * @param t 异常
   * @param status 响应状态码
   * @param customizer 错误详情定制器
   * @return 错误响应
   */
  default ProblemDetail handleException(
      Throwable t, HttpStatus status, ErrorDetailCustomizer customizer) {
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, t.getMessage());

    ErrorDetail errorDetail = createErrorDetail(t).setCode(status.name());

    customizer.customize(errorDetail);
    resolveException(t, pd, errorDetail, status);
    return pd;
  }

  /**
   * 创建错误详情。
   *
   * @param e 异常
   * @return 包含时间戳、链路 ID 与异常类名的错误详情
   */
  default ErrorDetail createErrorDetail(Throwable e) {
    return new ErrorDetail()
        .setTimestamp(Instant.now())
        .setTraceId(getTraceId())
        .setClassName(e.getClass().getName());
  }

  /**
   * 获取链路追踪器。
   *
   * @return 链路追踪器
   */
  Tracer getTrace();

  /**
   * 获取当前链路 ID。
   *
   * @return 链路 ID，无可用 Span 时为 null
   */
  default String getTraceId() {
    Span span = getTrace().currentSpan();
    return span != null ? span.context().traceId() : null;
  }

  /**
   * 解析异常并填充错误响应。
   *
   * <p>将错误详情写入响应属性，根据错误分类决定是否写入堆栈与记录日志，并设置响应标题。
   *
   * @param t 异常
   * @param problemDetail 错误响应
   * @param errorDetail 错误详情
   * @param httpStatus 响应状态码
   */
  default void resolveException(
      Throwable t, ProblemDetail problemDetail, ErrorDetail errorDetail, HttpStatus httpStatus) {
    problemDetail.setProperty("errors", errorDetail);

    ErrorCategory category = ErrorCategory.of(httpStatus.series());
    if (category.serverSide) {
      errorDetail.setStackTrace(t.getStackTrace());
    }

    if (category.serverSide) {
      LogHolder.log.error("{} : {}", category.title, problemDetail, t);
    } else {
      LogHolder.log.warn("{} : {}", category.title, problemDetail);
    }

    problemDetail.setTitle(category.title);
  }

  /** 错误详情定制器，用于在异常处理过程中补充或修改错误详情。 */
  @FunctionalInterface
  interface ErrorDetailCustomizer {
    /** 不做任何定制的空实现 */
    ErrorDetailCustomizer EMPTY = (e) -> {};

    /**
     * 定制错误详情。
     *
     * @param errorDetail 错误详情
     */
    void customize(ErrorDetail errorDetail);
  }

  /** 日志持有者，用于在接口中提供日志记录能力。 */
  @Slf4j
  final class LogHolder {}
}
