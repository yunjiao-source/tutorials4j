package tutorials4j.toolkit.data.mybatisplus.autoconfigure;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusPropertiesCustomizer;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.data.mybatisplus.component.AuditMetaObjectHandler;
import tutorials4j.toolkit.data.mybatisplus.component.IdentifierMybatisPlusPropertiesCustomizer;
import tutorials4j.toolkit.data.mybatisplus.interceptor.BlockAttackInterceptorCustomizer;
import tutorials4j.toolkit.data.mybatisplus.interceptor.MybatisPlusInterceptorCustomizer;
import tutorials4j.toolkit.data.mybatisplus.interceptor.OptimisticLockerInterceptorCustomizer;
import tutorials4j.toolkit.data.mybatisplus.interceptor.PaginationInnerInterceptorCustomizer;

/**
 * MyBatis-Plus 数据工具包的自动配置类。
 *
 * <p>注册审计字段填充处理器、雪花 ID 生成器配置器，并按顺序组装分页、乐观锁与防全表更新/删除拦截器；用户已自定义审计处理器或拦截器时， 相应 Bean 不再自动注册。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({MybatisPlusDataToolkitProperties.class})
public class MybatisPlusDataToolkitAutoConfiguration {
  /** 初始化时输出自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Mybatis-Plus Data Toolkit Auto Configuration");
  }

  /**
   * 创建审计字段自动填充处理器，用户未自定义 {@link MetaObjectHandler} 时生效。
   *
   * @return 审计元对象处理器
   */
  @Bean
  @ConditionalOnMissingBean
  MetaObjectHandler auditMetaObjectHandler() {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Audit Meta Object Handler");
    return new AuditMetaObjectHandler();
  }

  /**
   * 创建 MyBatis-Plus 属性自定义器，用于将全局主键生成器设置为雪花算法实现。
   *
   * @return MyBatis-Plus 属性自定义器
   */
  @Bean
  MybatisPlusPropertiesCustomizer identifierMybatisPlusPropertiesCustomizer() {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Identifier Mybatis Plus Properties Customizer");
    return new IdentifierMybatisPlusPropertiesCustomizer();
  }

  /**
   * 创建 MyBatis-Plus 拦截器，并按顺序应用所有拦截器自定义器。
   *
   * @param customizers 拦截器自定义器提供者
   * @return MyBatis-Plus 拦截器
   */
  @Bean
  @ConditionalOnMissingBean
  MybatisPlusInterceptor mybatisPlusInterceptor(
      ObjectProvider<MybatisPlusInterceptorCustomizer> customizers) {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Mybatis-Plus Interceptor");
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    customizers.orderedStream().forEach(customizer -> customizer.custom(interceptor));
    return interceptor;
  }

  /**
   * 创建分页拦截器自定义器，使用配置中的数据库类型。
   *
   * @param properties 数据工具包配置属性
   * @return 分页拦截器自定义器
   */
  @Bean
  MybatisPlusInterceptorCustomizer paginationInnerInterceptorCustomizer(
      MybatisPlusDataToolkitProperties properties) {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Pagination Inner Interceptor Customizer");
    return new PaginationInnerInterceptorCustomizer(properties.getDbType());
  }

  /**
   * 创建乐观锁拦截器自定义器。
   *
   * @return 乐观锁拦截器自定义器
   */
  @Bean
  MybatisPlusInterceptorCustomizer optimisticLockerInnerInterceptorCustomizer() {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Optimistic Locker Inner Interceptor Customizer");
    return new OptimisticLockerInterceptorCustomizer();
  }

  /**
   * 创建防全表更新/删除拦截器自定义器。
   *
   * @return 防全表更新/删除拦截器自定义器
   */
  @Bean
  MybatisPlusInterceptorCustomizer blockAttackInnerInterceptorCustomizer() {
    log.trace("[TOOLKIT-DATA-MYBATIS-PLUS] Block Attack Inner Interceptor Customizer");
    return new BlockAttackInterceptorCustomizer();
  }
}
