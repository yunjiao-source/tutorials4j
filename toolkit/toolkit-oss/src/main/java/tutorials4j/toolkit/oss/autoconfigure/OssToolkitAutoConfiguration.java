package tutorials4j.toolkit.oss.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileStorageService;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.oss.component.LoggingFileStorageAspect;
import tutorials4j.toolkit.oss.component.OssComponent;

/**
 * OSS 工具包自动配置，启用文件存储能力并注册文件存储日志切面。
 *
 * @author Yun Jiao
 */
@Slf4j
@EnableFileStorage
@AutoConfiguration
@EnableConfigurationProperties({OssProperties.class})
public class OssToolkitAutoConfiguration {
  /** 输出 OSS 自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-OSS] OSS Toolkit Auto Configuration");
  }

  /**
   * 注册文件存储日志切面。
   *
   * @return 文件存储日志切面
   */
  @Bean
  LoggingFileStorageAspect loggingFileStorageAspect() {
    log.trace("[TOOLKIT-OSS] Logging File Storage Aspect");
    return new LoggingFileStorageAspect();
  }

  @Bean
  OssComponent ossComponent(FileStorageService fileStorageService, OssProperties properties) {
    log.trace("[TOOLKIT-OSS] Oss Component");
    return new OssComponent(fileStorageService, properties);
  }
}
