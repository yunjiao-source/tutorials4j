package tutorials4j.toolkit.webflux.autoconfigure;

import io.micrometer.tracing.Tracer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.webflux.component.GlobalWebfluxExceptionHandler;

/**
 * Spring WebFlux 工具包自动配置，在响应式 Web 应用中装配全局异常处理器。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ConditionalOnWebApplication(type = Type.REACTIVE)
public class WebfluxToolkitAutoConfiguration {
  /** 启动时输出跟踪日志，标识 Spring WebFlux 工具包自动配置已加载。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-WEBFLUX] Webflux Toolkit Auto Configuration");
  }

  /**
   * 创建全局 Spring WebFlux 异常处理器，容器中已有同类型 Bean 时不注册。
   *
   * @param tracer 链路追踪器
   * @return 全局 Spring WebFlux 异常处理器
   */
  @Bean
  @ConditionalOnMissingBean
  GlobalWebfluxExceptionHandler globalWebfluxExceptionHandler(Tracer tracer) {
    log.trace("[TOOLKIT-WEBFLUX] Global Webflux Exception Handler");
    return new GlobalWebfluxExceptionHandler(tracer);
  }
}
