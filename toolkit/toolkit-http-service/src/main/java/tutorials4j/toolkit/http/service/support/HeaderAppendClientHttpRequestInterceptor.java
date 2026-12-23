package tutorials4j.toolkit.http.service.support;

import cn.dev33.satoken.same.SaSameUtil;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.util.SecurityUtils;

/**
 * HTTP 服务请求拦截器，为出站请求追加服务间调用令牌与当前登录账号请求头。
 *
 * @author Yun Jiao
 */
public class HeaderAppendClientHttpRequestInterceptor implements ClientHttpRequestInterceptor {

  /**
   * 在请求头中写入 Sa-Token 服务间调用令牌与登录账号后继续执行请求。
   *
   * @param request 出站请求
   * @param body 请求体
   * @param execution 请求执行链路
   * @return 请求响应
   * @throws IOException 执行请求时发生 I/O 异常
   */
  @Override
  public ClientHttpResponse intercept(
      HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
    HttpHeaders headers = request.getHeaders();
    headers.set(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken());
    headers.set(DefaultConsts.HTTP_HEADER_LOGIN_ID, SecurityUtils.getAccount());
    return execution.execute(request, body);
  }
}
