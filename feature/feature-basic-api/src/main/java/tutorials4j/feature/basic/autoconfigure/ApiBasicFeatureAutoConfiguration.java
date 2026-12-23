package tutorials4j.feature.basic.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.web.service.registry.ImportHttpServices;
import tutorials4j.feature.basic.api.BasicApiClient;
import tutorials4j.feature.core.consts.HttpServicesConsts;

/**
 * 基础功能 API 自动配置，导入并注册基础功能 HTTP 服务客户端。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ImportHttpServices(group = HttpServicesConsts.GROUP_BASIC, types = BasicApiClient.class)
public class ApiBasicFeatureAutoConfiguration {
  /** 输出自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-FEATURE-BASIC-API] Api Basic Feature Auto Configuration");
  }
}
