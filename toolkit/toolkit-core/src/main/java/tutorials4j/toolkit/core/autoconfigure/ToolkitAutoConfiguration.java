package tutorials4j.toolkit.core.autoconfigure;

import io.micrometer.tracing.Tracer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import tutorials4j.toolkit.core.concurrent.ScheduledThreadPoolExecutorHolder;
import tutorials4j.toolkit.core.concurrent.ThreadPoolExecutorHolder;
import tutorials4j.toolkit.core.context.SpelMethodBasedExpressionEvaluator;
import tutorials4j.toolkit.core.util.SpringUtils;
import tutorials4j.toolkit.core.web.GlobalWebExceptionHandler;

/**
 * Toolkit 自动配置。
 *
 * <p>注册工具类 Bean、线程池持有者、全局 Web 异常处理器与 SpEL 方法表达式求值器， 并根据 {@link ToolkitProperties} 初始化线程池实例。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@Import({SpringUtils.class})
@EnableConfigurationProperties({
  ToolkitProperties.class,
})
public class ToolkitAutoConfiguration {
  /** 输出自动配置加载日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT] Toolkit Auto Configuration");
  }

  /**
   * 创建并初始化计划任务线程池持有者。
   *
   * @param properties Toolkit 配置属性
   * @return 计划任务线程池持有者单例
   */
  @Bean(destroyMethod = "shutdown")
  ScheduledThreadPoolExecutorHolder scheduledThreadPoolExecutorHolder(
      ToolkitProperties properties) {
    log.trace("[TOOLKIT] Scheduled Thread Pool Executor Holder");
    ScheduledThreadPoolExecutorHolder.instance.initExecutor(
        properties.getScheduledThreadPoolExecutor());
    return ScheduledThreadPoolExecutorHolder.instance;
  }

  /**
   * 创建并初始化普通线程池持有者。
   *
   * @param properties Toolkit 配置属性
   * @return 普通线程池持有者单例
   */
  @Bean(destroyMethod = "shutdown")
  ThreadPoolExecutorHolder threadPoolExecutorHolder(ToolkitProperties properties) {
    log.trace("[TOOLKIT] Thread Pool Executor Holder");
    ThreadPoolExecutorHolder.instance.initExecutor(properties.getThreadPoolExecutor());
    return ThreadPoolExecutorHolder.instance;
  }

  /**
   * 创建全局 Web 异常处理器。
   *
   * @param tracer 链路追踪器
   * @return 全局 Web 异常处理器
   */
  @Bean
  GlobalWebExceptionHandler GlobalWebExceptionHandler(Tracer tracer) {
    log.trace("[TOOLKIT] Global Web Exception Handler");
    return new GlobalWebExceptionHandler(tracer);
  }

  /**
   * 创建 SpEL 方法表达式求值器。
   *
   * @return SpEL 方法表达式求值器
   */
  @Bean
  SpelMethodBasedExpressionEvaluator spelMethodBasedExpressionEvaluator() {
    log.trace("[TOOLKIT] Spel Method Based Expression Evaluator");
    return new SpelMethodBasedExpressionEvaluator();
  }
}
