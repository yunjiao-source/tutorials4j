package tutorials4j.feature.oss.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.web.service.registry.ImportHttpServices;
import tutorials4j.feature.core.consts.HttpServicesConsts;
import tutorials4j.feature.oss.api.OssApiClient;

/**
 * 对象存储功能 API 模块自动配置，将 {@link OssApiClient} 注册为 Spring HTTP Service 客户端。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ImportHttpServices(group = HttpServicesConsts.GROUP_OSS, types = OssApiClient.class)
public class ApiOssFeatureAutoConfiguration {
  /** 输出模块自动配置加载日志，便于排查装配情况。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-OSS-API] Api Oss Feature Auto Configuration");
  }
}
