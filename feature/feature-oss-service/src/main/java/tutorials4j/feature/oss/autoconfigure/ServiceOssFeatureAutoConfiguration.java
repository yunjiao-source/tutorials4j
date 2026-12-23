package tutorials4j.feature.oss.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

/**
 * 对象存储功能服务模块自动配置，扫描并注册 OSS 文件服务与相关组件。
 *
 * @author Yun Jiao
 */
@Slf4j
@AutoConfiguration
@ComponentScan(
    basePackages = {"tutorials4j.feature.oss.service", "tutorials4j.feature.oss.component"})
public class ServiceOssFeatureAutoConfiguration {
  /** 输出模块自动配置加载日志，便于排查装配情况。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-OSS-SERVICE] Service Oss Feature Auto Configuration");
  }
}
