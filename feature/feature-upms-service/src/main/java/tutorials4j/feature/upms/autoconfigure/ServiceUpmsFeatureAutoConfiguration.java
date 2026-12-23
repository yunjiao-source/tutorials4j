package tutorials4j.feature.upms.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import tutorials4j.feature.core.properties.UpmsFeatureProperties;

/**
 * UPMS 服务特性自动配置，启用异步与缓存，扫描服务组件并注册 UPMS 配置属性。
 *
 * @author YunJiao Yang
 */
@Slf4j
@EnableAsync
@EnableCaching
@AutoConfiguration
@ComponentScan(basePackages = {"tutorials4j.feature.upms.service"})
@EnableConfigurationProperties({
  UpmsFeatureProperties.class,
})
public class ServiceUpmsFeatureAutoConfiguration {
  /** 输出 Trace 日志，标识 UPMS 服务特性自动配置已加载。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-UPMS-SERVICE] Service UPMS Feature Auto Configuration");
  }
}
