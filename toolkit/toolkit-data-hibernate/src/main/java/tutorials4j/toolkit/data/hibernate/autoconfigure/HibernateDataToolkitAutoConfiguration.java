package tutorials4j.toolkit.data.hibernate.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import tutorials4j.toolkit.core.util.SecurityUtils;

/**
 * Hibernate 数据工具包的自动配置类。
 *
 * <p>启用 JPA 审计功能，并注册基于 Spring Security 当前登录账号的 {@link AuditorAware} 实现，用于自动填充实体的审计人字段。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableJpaAuditing
public class HibernateDataToolkitAutoConfiguration {
  /** 初始化时输出自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-DATA-HIBERNATE] Hibernate Data Toolkit Auto Configuration");
  }

  /**
   * 创建基于当前登录账号的审计人提供者。
   *
   * @return 审计人提供者，未登录时返回空 {@code Optional}
   */
  @Bean
  AuditorAware<String> simpleAuditorAware() {
    log.trace("[TOOLKIT-DATA-HIBERNATE] Simple Auditor Aware");
    return SecurityUtils::getAccountOptional;
  }
}
