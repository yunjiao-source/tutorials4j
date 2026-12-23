package tutorials4j.feature.basic.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

/**
 * 基础服务特性自动配置，启用缓存并扫描基础服务组件。
 *
 * @author YunJiao Yang
 */
@Slf4j
@EnableCaching
@AutoConfiguration
@ComponentScan(basePackages = {"tutorials4j.feature.basic.service"})
public class ServiceBasicFeatureAutoConfiguration {
  /** Bean 初始化完成后记录基础服务特性装配日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-BASIC-SERVICE] Service Basic Feature Auto Configuration");
  }
}
