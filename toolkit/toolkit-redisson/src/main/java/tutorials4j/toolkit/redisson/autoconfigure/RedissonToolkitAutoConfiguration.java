package tutorials4j.toolkit.redisson.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import tutorials4j.toolkit.core.context.SpelMethodBasedExpressionEvaluator;
import tutorials4j.toolkit.redisson.lock.RedissonBlockLockService;
import tutorials4j.toolkit.redisson.lock.RedissonBlockLockableAspect;
import tutorials4j.toolkit.redisson.lock.RedissonReentrantLockService;
import tutorials4j.toolkit.redisson.lock.RedissonReentrantLockableAspect;

/**
 * Redisson 工具包自动装配，注册阻塞式/可重入锁服务及其注解切面。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
public class RedissonToolkitAutoConfiguration {
  /** 输出 Redisson 工具包自动装配的跟踪日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-REDISSON] Redisson Toolkit Auto Configuration");
  }

  /**
   * 创建阻塞式锁服务并注入容器中的 Redisson 客户端。
   *
   * @param redissonClient Redisson 客户端
   * @return 全局共享的阻塞式锁服务实例
   */
  @Bean
  RedissonBlockLockService redissonBlockLockService(RedissonClient redissonClient) {
    log.trace("[TOOLKIT-REDISSON] Redisson Block Lock Service");
    RedissonBlockLockService.instance.setRedissonClient(redissonClient);
    return RedissonBlockLockService.instance;
  }

  /**
   * 创建可重入锁服务并注入容器中的 Redisson 客户端。
   *
   * @param redissonClient Redisson 客户端
   * @return 全局共享的可重入锁服务实例
   */
  @Bean
  RedissonReentrantLockService redissonReentrantLockService(RedissonClient redissonClient) {
    log.trace("[TOOLKIT-REDISSON] Redisson Reentrant Lock Service");
    RedissonReentrantLockService.instance.setRedissonClient(redissonClient);
    return RedissonReentrantLockService.instance;
  }

  /**
   * 创建阻塞式 Redisson 锁注解切面。
   *
   * @param spelMethodBasedExpressionEvaluator SpEL 表达式求值器
   * @param redissonBlockLockService 阻塞式锁服务
   * @return 阻塞式锁注解切面
   */
  @Bean
  RedissonBlockLockableAspect redissonBlockLockableAspect(
      SpelMethodBasedExpressionEvaluator spelMethodBasedExpressionEvaluator,
      RedissonBlockLockService redissonBlockLockService) {
    log.trace("[TOOLKIT-REDISSON] Redisson Block Lockable Aspect");
    return new RedissonBlockLockableAspect(
        spelMethodBasedExpressionEvaluator, redissonBlockLockService);
  }

  /**
   * 创建可重入 Redisson 锁注解切面。
   *
   * @param spelMethodBasedExpressionEvaluator SpEL 表达式求值器
   * @param redissonReentrantLockService 可重入锁服务
   * @return 可重入锁注解切面
   */
  @Bean
  RedissonReentrantLockableAspect redissonReentrantLockableAspect(
      SpelMethodBasedExpressionEvaluator spelMethodBasedExpressionEvaluator,
      RedissonReentrantLockService redissonReentrantLockService) {
    log.trace("[TOOLKIT-REDISSON] Redisson Reentrant Lockable Aspect");
    return new RedissonReentrantLockableAspect(
        spelMethodBasedExpressionEvaluator, redissonReentrantLockService);
  }
}
