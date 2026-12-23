package tutorials4j.toolkit.cache.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.cache.CacheManagerCreator;
import tutorials4j.toolkit.cache.component.CacheManagerFactory;

/**
 * 缓存工具包的 Spring Boot 自动配置，收集缓存管理器创建器并注册缓存管理器工厂。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({CacheToolkitProperties.class})
public class CacheToolkitAutoConfiguration {
  /** 初始化时输出自动配置日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-CACHE] Cache Toolkit Auto Configuration");
  }

  /**
   * 创建并初始化缓存管理器工厂，注入所有缓存管理器创建器。
   *
   * @param creators 缓存管理器创建器提供者
   * @return 缓存管理器工厂单例
   */
  @Bean
  CacheManagerFactory cacheManagerFactory(ObjectProvider<CacheManagerCreator<?>> creators) {
    log.trace("[TOOLKIT-CACHE] Cache Manager Factory");
    CacheManagerFactory.instance.setCreators(creators.orderedStream().toList());
    return CacheManagerFactory.instance;
  }
}
