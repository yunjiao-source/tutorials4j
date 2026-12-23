package tutorials4j.feature.upms.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * UPMS 功能 Web 模块自动配置，扫描并注册 UPMS 相关的 REST 控制器。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = {"tutorials4j.feature.upms.controller"})
public class WebUpmsFeatureAutoConfiguration {
  /** 输出模块自动配置加载日志，便于排查装配情况。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-UPMS-WEB] Web UPMS Feature Auto Configuration");
  }
}
