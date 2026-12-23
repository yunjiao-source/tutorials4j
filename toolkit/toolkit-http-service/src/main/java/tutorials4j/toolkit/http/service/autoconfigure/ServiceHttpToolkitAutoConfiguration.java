package tutorials4j.toolkit.http.service.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import tutorials4j.toolkit.http.service.support.HeaderAppendClientHttpRequestInterceptor;

/**
 * Servlet Web 应用下的 HTTP 服务客户端自动装配，为所有 HTTP 服务分组统一追加请求拦截器。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ConditionalOnWebApplication(type = Type.SERVLET)
public class ServiceHttpToolkitAutoConfiguration {
  /** 输出 HTTP 服务工具包自动装配的跟踪日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-HTTP-SERVICE] Service Http Toolkit Auto Configuration");
  }

  /**
   * 创建 HTTP 服务分组配置器，为每个客户端注册请求头追加拦截器。
   *
   * @return HTTP 服务分组配置器
   */
  @Bean
  RestClientHttpServiceGroupConfigurer toolkitRestClientHttpServiceGroupConfigurer() {
    log.trace("[TOOLKIT-HTTP-SERVICE] Toolkit Rest Client Http Service Group Configurer");
    HeaderAppendClientHttpRequestInterceptor interceptor =
        new HeaderAppendClientHttpRequestInterceptor();
    return groups ->
        groups.forEachClient(
            (group, builder) -> {
              builder.requestInterceptor(interceptor);
            });
  }
}
