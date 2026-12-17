package tutorials4j.toolkit.oss.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.oss.component.LoggingFileStorageAspect;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Slf4j
@EnableFileStorage
@AutoConfiguration
@EnableConfigurationProperties({OssProperties.class})
public class OssToolkitAutoConfiguration {
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-OSS] OSS Toolkit Auto Configuration");
  }

  @Bean
  LoggingFileStorageAspect loggingFileStorageAspect() {
    log.trace("[TOOLKIT-OSS] Logging File Storage Aspect");
    return new LoggingFileStorageAspect();
  }
}
