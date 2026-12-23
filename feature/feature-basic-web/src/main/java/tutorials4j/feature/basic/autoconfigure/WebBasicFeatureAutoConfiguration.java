package tutorials4j.feature.basic.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 基础 Web 特性自动配置，扫描基础 Web 控制器组件。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = {"tutorials4j.feature.basic.controller"})
public class WebBasicFeatureAutoConfiguration {
  /** Bean 初始化完成后记录基础 Web 特性装配日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-BASIC-WEB] Web Basic Feature Auto Configuration");
  }
}
