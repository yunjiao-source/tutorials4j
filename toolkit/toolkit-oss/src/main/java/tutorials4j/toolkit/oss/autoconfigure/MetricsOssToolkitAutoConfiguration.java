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
 * TODO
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
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-OSS] Metrics Oss Toolkit Auto Configuration");
  }

  @Bean
  @ConditionalOnMissingBean
  FileStorageMetricsCollector fileStorageMetricsCollector(
      MeterRegistry registry, OssProperties properties) {
    log.trace("[TOOLKIT-OSS] File Storage Metrics Collector");
    return new FileStorageMetricsCollector(registry, properties.getMetrics());
  }

  @Bean
  @Order(Ordered.HIGHEST_PRECEDENCE)
  @ConditionalOnMissingBean
  MetricsFileStorageAspect metricsFileStorageAspect(
      FileStorageMetricsCollector collector, MeterRegistry registry) {
    log.trace("[TOOLKIT-OSS] Metrics File Storage Aspect");
    return new MetricsFileStorageAspect(registry, collector);
  }
}
