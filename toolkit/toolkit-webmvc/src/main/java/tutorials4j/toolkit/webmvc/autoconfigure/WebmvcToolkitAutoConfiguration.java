package tutorials4j.toolkit.webmvc.autoconfigure;

import io.micrometer.tracing.Tracer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.webmvc.component.GlobalWebmvcExceptionHandler;

/**
 * Spring MVC 工具包自动配置，在 Servlet Web 应用中装配全局异常处理器。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ConditionalOnWebApplication(type = Type.SERVLET)
public class WebmvcToolkitAutoConfiguration {
  /** 启动时输出跟踪日志，标识 Spring MVC 工具包自动配置已加载。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-WEBMVC] Webmvc Toolkit Auto Configuration");
  }

  /**
   * 创建全局 Spring MVC 异常处理器，容器中已有同类型 Bean 时不注册。
   *
   * @param tracer 链路追踪器
   * @return 全局 Spring MVC 异常处理器
   */
  @Bean
  @ConditionalOnMissingBean
  GlobalWebmvcExceptionHandler globalWebmvcExceptionHandler(Tracer tracer) {
    log.trace("[TOOLKIT-WEBMVC] Global Webmvc Exception Handler");
    return new GlobalWebmvcExceptionHandler(tracer);
  }
}
