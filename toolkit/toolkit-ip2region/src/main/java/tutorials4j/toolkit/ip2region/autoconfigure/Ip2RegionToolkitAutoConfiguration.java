package tutorials4j.toolkit.ip2region.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.ip2region.component.Ip2RegionSearcher;

/**
 * ip2region 工具包自动装配，注册离线 IP 归属地查询组件。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({
  Ip2RegionToolkitProperties.class,
})
public class Ip2RegionToolkitAutoConfiguration {
  /** 输出 ip2region 工具包自动装配的跟踪日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-IP2REGION] Ip2Region Toolkit Auto Configuration");
  }

  /**
   * 创建 ip2region 查询组件。
   *
   * @param properties ip2region 配置属性
   * @return ip2region 查询组件
   */
  @Bean
  Ip2RegionSearcher ip2RegionSearcher(Ip2RegionToolkitProperties properties) {
    log.trace("[TOOLKIT-IP2REGION] Ip2 Region Searcher");
    return new Ip2RegionSearcher(properties);
  }
}
