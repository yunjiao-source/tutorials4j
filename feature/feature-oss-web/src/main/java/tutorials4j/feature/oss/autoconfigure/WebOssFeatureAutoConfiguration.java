package tutorials4j.feature.oss.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 对象存储功能 Web 模块自动配置，扫描并注册 OSS 相关的 REST 控制器。
 *
 * @author Yun Jiao
 */
@Slf4j
@AutoConfiguration
@ComponentScan(basePackages = {"tutorials4j.feature.oss.controller"})
public class WebOssFeatureAutoConfiguration {
  /** 输出模块自动配置加载日志，便于排查装配情况。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-OSS-WEB] Web Oss Feature Auto Configuration");
  }
}
