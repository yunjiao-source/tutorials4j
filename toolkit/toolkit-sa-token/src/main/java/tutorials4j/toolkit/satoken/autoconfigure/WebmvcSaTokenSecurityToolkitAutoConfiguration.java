package tutorials4j.toolkit.satoken.autoconfigure;

import cn.dev33.satoken.filter.SaFilterErrorStrategy;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tutorials4j.toolkit.satoken.autoconfigure.SaTokenSecurityToolkitProperties.FilterOptions;
import tutorials4j.toolkit.satoken.autoconfigure.SaTokenSecurityToolkitProperties.InterceptorOptions;
import tutorials4j.toolkit.satoken.filter.SecurityContextServletFilter;
import tutorials4j.toolkit.satoken.func.CompositeSaParamFunction;
import tutorials4j.toolkit.satoken.strategy.CompositeSaFilterAuthStrategy;

/**
 * Servlet Web 应用的 Sa-Token 安全工具包自动配置，装配 SaServletFilter、安全上下文过滤器， 并通过 WebMvc 配置注册 Sa-Token 拦截器。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@ConditionalOnClass(SaServletFilter.class)
@ConditionalOnWebApplication(type = Type.SERVLET)
public class WebmvcSaTokenSecurityToolkitAutoConfiguration {
  /** 启动时输出跟踪日志，标识 Servlet 版 Sa-Token 安全工具包自动配置已加载。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-SA-TOKEN] Webmvc Sa-Token Security Toolkit Auto Configuration");
  }

  /**
   * 创建 Sa-Token Servlet 过滤器，并应用配置中的包含/排除路由、鉴权策略、前置策略和异常处理策略。
   *
   * @param saFilterErrorStrategy 过滤器异常处理策略
   * @param compositeSaFilterAuthStrategy 组合鉴权策略
   * @param properties 安全工具包配置
   * @return 配置完成的 Sa-Token Servlet 过滤器
   */
  @Bean
  SaServletFilter saServletFilter(
      SaFilterErrorStrategy saFilterErrorStrategy,
      CompositeSaFilterAuthStrategy compositeSaFilterAuthStrategy,
      SaTokenSecurityToolkitProperties properties) {
    log.trace("[TOOLKIT-SA-TOKEN] Sa Servlet Filter");
    FilterOptions options = properties.getFilter();
    return new SaServletFilter()
        .addInclude(options.getIncludeUrls().toArray(new String[0]))
        .addExclude(options.getExcludeUrls().toArray(new String[0]))
        .setAuth(compositeSaFilterAuthStrategy.newInstanceBy(options.getAuthStrategies()))
        .setBeforeAuth(
            compositeSaFilterAuthStrategy.newInstanceBy(options.getBeforeAuthStrategies()))
        .setError(saFilterErrorStrategy);
  }

  /**
   * 创建安全上下文过滤器，并应用配置中的包含/排除路由。
   *
   * @param properties 安全工具包配置
   * @return 安全上下文过滤器
   */
  @Bean
  SecurityContextServletFilter securityContextServletFilter(
      SaTokenSecurityToolkitProperties properties) {
    log.trace("[TOOLKIT-SA-TOKEN] Security Context Servlet Filter");
    FilterOptions options = properties.getFilter();
    return new SecurityContextServletFilter()
        .addInclude(options.getIncludeUrls().toArray(new String[0]))
        .addExclude(options.getExcludeUrls().toArray(new String[0]));
  }

  /** WebMvc 配置器，按配置的路径模式注册 Sa-Token 拦截器及其参数函数。 */
  @Configuration
  @RequiredArgsConstructor
  public static class SecurityToolkitWebMvcConfigurer implements WebMvcConfigurer {
    private final SaTokenSecurityToolkitProperties properties;
    private final CompositeSaParamFunction compositeSaParamFunction;

    /**
     * 注册 Sa-Token 拦截器，使用配置的参数函数与注解处理开关，并限定拦截路径范围。
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
      InterceptorOptions options = properties.getInterceptor();
      registry
          .addInterceptor(
              new SaInterceptor(
                      compositeSaParamFunction.newInstanceBy(
                          properties.getInterceptor().getParamFunctions()))
                  .isAnnotation(options.isHandleAnnotation()))
          .addPathPatterns(options.getIncludePathPatterns())
          .excludePathPatterns(options.getExcludePathPatterns());
    }
  }
}
