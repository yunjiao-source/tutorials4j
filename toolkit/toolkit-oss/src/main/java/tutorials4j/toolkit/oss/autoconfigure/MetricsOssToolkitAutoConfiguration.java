package tutorials4j.toolkit.oss.autoconfigure;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import tutorials4j.toolkit.core.constant.PropertyConsts;
import tutorials4j.toolkit.oss.metrics.FileStorageMetricsCollector;
import tutorials4j.toolkit.oss.metrics.MetricsFileStorageAspect;

/**
 * OSS 指标监控自动配置，在存在 {@link MeterRegistry} 且未禁用指标功能时，注册文件存储指标收集器与指标切面。
 *
 * @author Yun Jiao
 */
@Slf4j
@AutoConfiguration
@ConditionalOnBean({MeterRegistry.class})
@ConditionalOnProperty(
    prefix = PropertyConsts.PROPERTY_TOOLKIT_OSS + ".metrics",
    name = PropertyConsts.PROPERTY_ENABLED,
    havingValue = "true",
    matchIfMissing = true)
public class MetricsOssToolkitAutoConfiguration {
  /** 输出 OSS 指标自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-OSS] Metrics Oss Toolkit Auto Configuration");
  }

  /**
   * 注册文件存储指标收集器。
   *
   * @param registry 指标注册表
   * @param properties OSS 配置属性
   * @return 文件存储指标收集器
   */
  @Bean
  @ConditionalOnMissingBean
  FileStorageMetricsCollector fileStorageMetricsCollector(
      MeterRegistry registry, OssProperties properties) {
    log.trace("[TOOLKIT-OSS] File Storage Metrics Collector");
    return new FileStorageMetricsCollector(registry, properties.getMetrics());
  }

  /**
   * 注册文件存储指标切面。
   *
   * @param collector 文件存储指标收集器
   * @param registry 指标注册表
   * @return 文件存储指标切面
   */
  @Bean
  @Order(Ordered.HIGHEST_PRECEDENCE)
  @ConditionalOnMissingBean
  MetricsFileStorageAspect metricsFileStorageAspect(
      FileStorageMetricsCollector collector, MeterRegistry registry) {
    log.trace("[TOOLKIT-OSS] Metrics File Storage Aspect");
    return new MetricsFileStorageAspect(registry, collector);
  }
}
