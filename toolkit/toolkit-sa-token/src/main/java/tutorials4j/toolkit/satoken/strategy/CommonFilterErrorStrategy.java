package tutorials4j.toolkit.satoken.strategy;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import cn.dev33.satoken.exception.SameTokenInvalidException;
import cn.dev33.satoken.filter.SaFilterErrorStrategy;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tutorials4j.toolkit.core.web.HandleException;
import tutorials4j.toolkit.satoken.exception.BlockUrlException;

/**
 * Sa-Token 过滤器异常处理策略，将 Sa-Token 异常转换为 {@link ProblemDetail}， 并作为响应体输出。
 *
 * @author YunJiao Yang
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@RequiredArgsConstructor
public class CommonFilterErrorStrategy implements SaFilterErrorStrategy, HandleException {
  private final Tracer tracer;

  /**
   * 处理控制器抛出的 Sa-Token 异常。
   *
   * @param e Sa-Token 异常
   * @return 问题详情
   */
  @ExceptionHandler(SaTokenException.class)
  public ProblemDetail handlerSaTokenException(SaTokenException e) {
    return handleThrowable(e);
  }

  /**
   * 将过滤器捕获的异常转换为问题详情，写入响应状态码并返回 JSON 字符串。
   *
   * @param t 过滤器捕获的异常
   * @return 问题详情对应的 JSON 字符串
   */
  @Override
  public Object run(Throwable t) {
    ProblemDetail problemDetail = handleThrowable(t);
    // 获取响应对象，用于设置状态码和响应头
    SaResponse response = SaHolder.getResponse();
    response.setStatus(problemDetail.getStatus());
    return SaManager.getSaJsonTemplate().objectToJson(problemDetail);
  }

  /**
   * 将异常转换为问题详情，并根据 Sa-Token 异常类型确定状态码与提示信息。
   *
   * @param t 待处理的异常
   * @return 问题详情
   */
  protected ProblemDetail handleThrowable(Throwable t) {
    String deltail = "";
    // 获取响应对象，用于设置状态码和响应头
    if (t instanceof SaTokenException saTokenException) {
      HttpStatus httpStatus = HttpStatus.UNPROCESSABLE_CONTENT;
      if (t instanceof NotLoginException notLoginException) {
        httpStatus = HttpStatus.UNAUTHORIZED;
        deltail =
            switch (notLoginException.getType()) {
              case NotLoginException.TOKEN_TIMEOUT, NotLoginException.TOKEN_FREEZE -> "登录已过期，请重新登录";
              case NotLoginException.BE_REPLACED -> "当前账号已在其他设备登录，您已被强制下线";
              case NotLoginException.KICK_OUT -> "账号已被管理员强制下线";
              default -> "登录状态异常，请重新登录";
            };
      } else if (t instanceof NotPermissionException
          || t instanceof NotRoleException
          || t instanceof DisableServiceException
          || t instanceof BlockUrlException) {
        httpStatus = HttpStatus.FORBIDDEN;
        deltail = "没有访问权限，请联系管理员授权";
      } else if (t instanceof SameTokenInvalidException) {
        httpStatus = HttpStatus.FORBIDDEN;
        deltail = "无效Same-Token：禁止直接访问后端服务";
      }

      return createProblemDetail(saTokenException, httpStatus, deltail);
    }

    return handleException(t, HttpStatus.INTERNAL_SERVER_ERROR);
  }

  /**
   * 基于 Sa-Token 异常创建问题详情，写入异常码并在需要时覆盖提示信息。
   *
   * @param saTokenException Sa-Token 异常
   * @param httpStatus HTTP 状态码
   * @param deltail 自定义提示信息，为空时保留默认详情
   * @return 问题详情
   */
  protected ProblemDetail createProblemDetail(
      SaTokenException saTokenException, HttpStatus httpStatus, String deltail) {
    ProblemDetail problemDetail =
        handleException(
            saTokenException,
            httpStatus,
            (errorDetail -> {
              errorDetail.addParam("code", saTokenException.getCode());
            }));
    if (StringUtils.isNotBlank(deltail)) {
      problemDetail.setDetail(deltail);
    }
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
