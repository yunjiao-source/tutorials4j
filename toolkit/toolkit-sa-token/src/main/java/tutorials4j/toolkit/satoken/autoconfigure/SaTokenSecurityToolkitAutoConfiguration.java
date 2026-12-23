package tutorials4j.toolkit.satoken.autoconfigure;

import cn.dev33.satoken.filter.SaFilterErrorStrategy;
import io.micrometer.tracing.Tracer;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tutorials4j.toolkit.satoken.component.SaLogForSlf4j;
import tutorials4j.toolkit.satoken.func.CheckLoginSaParamFunction;
import tutorials4j.toolkit.satoken.func.CompositeSaParamFunction;
import tutorials4j.toolkit.satoken.func.NamedSaParamFunction;
import tutorials4j.toolkit.satoken.strategy.BlockUrlsSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.CheckLoginSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.CommonFilterErrorStrategy;
import tutorials4j.toolkit.satoken.strategy.CompositeSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.CorsSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.LoggingSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.NamedSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.OAuth2FilterErrorStrategy;
import tutorials4j.toolkit.satoken.strategy.OptionsMethodSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.SameTokenSaFilterAuthStrategy;
import tutorials4j.toolkit.satoken.strategy.WhiteUrlsSaFilterAuthStrategy;

/**
 * Sa-Token 安全工具包自动配置，注册日志桥接、鉴权策略与参数函数 Bean， 并根据 OAuth2 相关异常类是否存在选择对应的过滤器异常处理策略。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({
  SaTokenSecurityToolkitProperties.class,
})
public class SaTokenSecurityToolkitAutoConfiguration {
  /** 启动时输出跟踪日志，标识 Sa-Token 安全工具包自动配置已加载。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-SA-TOKEN] Sa-Token Security Toolkit Auto Configuration");
  }

  /**
   * 注册基于 SLF4J 的 Sa-Token 日志桥接实现。
   *
   * @return Sa-Token 日志实现
   */
  @Bean
  SaLogForSlf4j saLogForSlf4j() {
    log.trace("[TOOLKIT-SA-TOKEN] Sa Log For Slf4j");
    return new SaLogForSlf4j();
  }

  /**
   * 汇总容器中的命名鉴权策略，构建组合鉴权策略。
   *
   * @param strategies 容器中的命名鉴权策略提供器
   * @return 组合鉴权策略
   */
  @Bean
  CompositeSaFilterAuthStrategy compositeSaFilterAuthStrategy(
      ObjectProvider<NamedSaFilterAuthStrategy> strategies) {
    log.trace("[TOOLKIT-SA-TOKEN] Composite Sa Filter Auth Strategy");
    List<NamedSaFilterAuthStrategy> list = strategies.orderedStream().toList();
    if (!list.isEmpty()) {
      log.trace(
          "[TOOLKIT-SA-TOKEN] SaFilterAuthStrategy注入：{}",
          list.stream()
              .map(NamedSaFilterAuthStrategy::getClass)
              .map(Class::getSimpleName)
              .collect(Collectors.joining(",")));
    }
    return new CompositeSaFilterAuthStrategy(list);
  }

  /**
   * 汇总容器中的命名参数函数，构建组合参数函数。
   *
   * @param functions 容器中的命名参数函数提供器
   * @return 组合参数函数
   */
  @Bean
  CompositeSaParamFunction compositeSaParamFunction(
      ObjectProvider<NamedSaParamFunction> functions) {
    log.trace("[TOOLKIT-SA-TOKEN] Composite Sa Param Function");
    List<NamedSaParamFunction> list = functions.orderedStream().toList();
    if (!list.isEmpty()) {
      log.trace(
          "[TOOLKIT-SA-TOKEN] SaParamFunction注入：{}",
          list.stream()
              .map(NamedSaParamFunction::getClass)
              .map(Class::getSimpleName)
              .collect(Collectors.joining(",")));
    }
    return new CompositeSaParamFunction(list);
  }

  /**
   * 注册登录校验参数函数。
   *
   * @return 登录校验参数函数
   */
  @Bean
  CheckLoginSaParamFunction checkLoginSaParamFunction() {
    log.trace("[TOOLKIT-SA-TOKEN] Check Login Sa Param Function");
    return new CheckLoginSaParamFunction();
  }

  /**
   * 注册禁止访问 URL 的鉴权策略。
   *
   * @param properties 安全工具包配置
   * @return 禁止访问 URL 鉴权策略
   */
  @Bean
  BlockUrlsSaFilterAuthStrategy blockUrlsSaFilterAuthStrategy(
      SaTokenSecurityToolkitProperties properties) {
    log.trace("[TOOLKIT-SA-TOKEN] Block Urls Sa Filter Auth Strategy");
    return new BlockUrlsSaFilterAuthStrategy(properties.getFilter().getBlockUrls());
  }

  /**
   * 注册登录状态校验鉴权策略。
   *
   * @return 登录状态校验鉴权策略
   */
  @Bean
  CheckLoginSaFilterAuthStrategy checkLoginSaFilterAuthStrategy() {
    log.trace("[TOOLKIT-SA-TOKEN] Check Login Sa Filter Auth Strategy");
    return new CheckLoginSaFilterAuthStrategy();
  }

  /**
   * 注册鉴权日志记录策略。
   *
   * @return 鉴权日志记录策略
   */
  @Bean
  LoggingSaFilterAuthStrategy loggingSaFilterAuthStrategy() {
    log.trace("[TOOLKIT-SA-TOKEN] Logging Sa Filter Auth Strategy");
    return new LoggingSaFilterAuthStrategy();
  }

  /**
   * 注册 Same-Token 校验策略。
   *
   * @return Same-Token 校验策略
   */
  @Bean
  SameTokenSaFilterAuthStrategy sameTokenSaFilterAuthStrategy() {
    log.trace("[TOOLKIT-SA-TOKEN] Same Token Sa Filter Auth Strategy");
    return new SameTokenSaFilterAuthStrategy();
  }

  /**
   * 注册白名单 URL 放行策略。
   *
   * @param properties 安全工具包配置
   * @return 白名单 URL 放行策略
   */
  @Bean
  WhiteUrlsSaFilterAuthStrategy whiteUrlsSaFilterAuthStrategy(
      SaTokenSecurityToolkitProperties properties) {
    log.trace("[TOOLKIT-SA-TOKEN] White Urls Sa Filter Auth Strategy");
    return new WhiteUrlsSaFilterAuthStrategy(properties.getFilter().getWhiteUrls());
  }

  /**
   * 注册放行 OPTIONS 预检请求的前置策略。
   *
   * @return OPTIONS 请求前置策略
   */
  @Bean
  OptionsMethodSaFilterAuthStrategy optionsBeforeSaFilterAuthStrategy() {
    log.trace("[TOOLKIT-SA-TOKEN] Options Method Before Sa Filter Auth Strategy");
    return new OptionsMethodSaFilterAuthStrategy();
  }

  /**
   * 注册写入 CORS 响应头的前置策略。
   *
   * @return CORS 响应头前置策略
   */
  @Bean
  CorsSaFilterAuthStrategy corsBeforeSaFilterAuthStrategy() {
    log.trace("[TOOLKIT-SA-TOKEN] Cors Before Sa Filter Auth Strategy");
    return new CorsSaFilterAuthStrategy();
  }

  /** 未引入 Sa-Token OAuth2 模块时使用的通用过滤器异常策略配置。 */
  @Configuration(proxyBeanMethods = false)
  @ConditionalOnMissingClass("cn.dev33.satoken.exception.SaOAuth2Exception")
  static class CommonStrategyConfig {
    /**
     * 注册通用 Sa-Token 过滤器异常策略。
     *
     * @param tracer 链路追踪器
     * @return 通用过滤器异常策略
     */
    @Bean
    SaFilterErrorStrategy commonFilterErrorStrategy(Tracer tracer) {
      log.trace("[TOOLKIT-SA-TOKEN] Common Sa Filter Error Strategy");
      return new CommonFilterErrorStrategy(tracer);
    }
  }

  /** 引入 Sa-Token OAuth2 模块时使用的 OAuth2 过滤器异常策略配置。 */
  @Configuration(proxyBeanMethods = false)
  @ConditionalOnClass(name = "cn.dev33.satoken.exception.SaOAuth2Exception")
  static class OAuth2StrategyConfig {
    /**
     * 注册支持 OAuth2 异常的过滤器异常策略。
     *
     * @param tracer 链路追踪器
     * @return OAuth2 过滤器异常策略
     */
    @Bean
    SaFilterErrorStrategy oauth2FilterErrorStrategy(Tracer tracer) {
      log.trace("[TOOLKIT-SA-TOKEN] OAuth2 Sa Filter Error Strategy");
      return new OAuth2FilterErrorStrategy(tracer);
    }
  }
}
