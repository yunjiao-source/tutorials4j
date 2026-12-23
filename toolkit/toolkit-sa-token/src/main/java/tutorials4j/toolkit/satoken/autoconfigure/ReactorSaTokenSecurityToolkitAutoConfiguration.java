package tutorials4j.toolkit.satoken.autoconfigure;

import cn.dev33.satoken.filter.SaFilterErrorStrategy;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.satoken.strategy.CompositeSaFilterAuthStrategy;

/**
 * 响应式 Web 应用的 Sa-Token 安全工具包自动配置，负责装配 SaReactorFilter， 并绑定请求范围、鉴权策略与异常处理策略。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ConditionalOnClass(SaReactorFilter.class)
@ConditionalOnWebApplication(type = Type.REACTIVE)
public class ReactorSaTokenSecurityToolkitAutoConfiguration {
  /** 启动时输出跟踪日志，标识响应式 Sa-Token 安全工具包自动配置已加载。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-SA-TOKEN] Reactor Sa-Token Security Toolkit Auto Configuration");
  }

  /**
   * 创建响应式 Sa-Token 过滤器，并应用配置中的包含/排除路由、鉴权策略、前置策略和异常处理策略。
   *
   * @param saFilterErrorStrategy 过滤器异常处理策略
   * @param strategy 组合鉴权策略
   * @param properties 安全工具包配置
   * @return 配置完成的响应式 Sa-Token 过滤器
   */
  @Bean
  SaReactorFilter saReactorFilter(
      SaFilterErrorStrategy saFilterErrorStrategy,
      CompositeSaFilterAuthStrategy strategy,
      SaTokenSecurityToolkitProperties properties) {
    log.trace("[TOOLKIT-SA-TOKEN] Sa Reactor Filter");
    var options = properties.getFilter();
    return new SaReactorFilter()
        .addInclude(options.getIncludeUrls().toArray(new String[] {}))
        .addExclude(options.getExcludeUrls().toArray(new String[] {}))
        .setAuth(strategy.newInstanceBy(options.getAuthStrategies()))
        .setBeforeAuth(strategy.newInstanceBy(options.getBeforeAuthStrategies()))
        .setError(saFilterErrorStrategy);
  }
}
