package tutorials4j.feature.oss.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.web.service.registry.ImportHttpServices;
import tutorials4j.feature.core.consts.HttpServicesConsts;
import tutorials4j.feature.oss.api.OssApiClient;

/**
 * TODO
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ImportHttpServices(group = HttpServicesConsts.GROUP_OSS, types = OssApiClient.class)
public class ApiOssFeatureAutoConfiguration {
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-OSS-API] Api Oss Feature Auto Configuration");
  }
}
