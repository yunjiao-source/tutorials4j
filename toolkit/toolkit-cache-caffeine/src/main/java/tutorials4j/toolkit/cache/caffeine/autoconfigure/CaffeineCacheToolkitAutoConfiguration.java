package tutorials4j.toolkit.cache.caffeine.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.cache.caffeine.component.CaffeineCacheManagerCreator;
import tutorials4j.toolkit.cache.caffeine.component.CaffeineNamedCacheManager;
import tutorials4j.toolkit.cache.context.ConditionalOnCaffeineCacheType;

/**
 * Caffeine 缓存工具包的 Spring Boot 自动配置，注册缓存管理器创建器与命名缓存管理器。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({
  CaffeineCacheToolkitProperties.class,
})
public class CaffeineCacheToolkitAutoConfiguration {
  /** 初始化时输出自动配置日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-CACHE-CAFFEINE] Caffeine Cache Toolkit Auto Configuration");
  }

  /**
   * 创建 Caffeine 缓存管理器创建器。
   *
   * @param properties Caffeine 缓存配置属性
   * @return 缓存管理器创建器
   */
  @Bean
  CaffeineCacheManagerCreator caffeineCacheManagerCreator(
      CaffeineCacheToolkitProperties properties) {
    log.trace("[TOOLKIT-CACHE-CAFFEINE] Caffeine Cache Manager Creator");
    return new CaffeineCacheManagerCreator(properties);
  }

  /**
   * 当前缓存类型为 Caffeine 时注册命名缓存管理器。
   *
   * @param caffeineCacheManagerCreator Caffeine 缓存管理器创建器
   * @return 命名缓存管理器
   */
  @Bean
  @ConditionalOnCaffeineCacheType
  CaffeineNamedCacheManager caffeineNamedCacheManager(
      CaffeineCacheManagerCreator caffeineCacheManagerCreator) {
    log.trace("[TOOLKIT-CACHE-CAFFEINE] Caffeine Named Cache Manager");
    return caffeineCacheManagerCreator.getInstance();
  }
}
