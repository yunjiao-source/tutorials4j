package tutorials4j.toolkit.cache.redis.autoconfigure;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import tutorials4j.toolkit.cache.context.ConditionalOnRedisCacheType;
import tutorials4j.toolkit.cache.redis.component.RedisCacheManagerCreator;
import tutorials4j.toolkit.cache.redis.component.RedisNamedCacheManager;
import tutorials4j.toolkit.cache.redis.component.RedisTemplateDecorator;
import tutorials4j.toolkit.cache.redis.lock.RedisLockService;
import tutorials4j.toolkit.cache.redis.lock.RedisLockableAspect;
import tutorials4j.toolkit.cache.redis.script.RedisScriptExecutor;
import tutorials4j.toolkit.cache.redis.support.RedisNamedCacheConfigurationCustomizer;
import tutorials4j.toolkit.cache.redis.support.RedisNamedCacheManagerCustomizer;
import tutorials4j.toolkit.cache.redis.support.ToolkitKeySerializer;
import tutorials4j.toolkit.core.context.SpelMethodBasedExpressionEvaluator;
import tutorials4j.toolkit.json.component.ObjectMapperCreator;

/**
 * Redis 缓存工具包的 Spring Boot 自动配置，注册缓存管理器、Redis 模板、脚本执行器与分布式锁相关组件。
 *
 * @author YunJiao Yang
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({
  RedisCacheToolkitProperties.class,
})
public class RedisCacheToolkitAutoConfiguration {
  /** 初始化时输出自动配置日志。 */
  @PostConstruct
  public void postConstruct() {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Cache Toolkit Auto Configuration");
  }

  /**
   * 创建 Redis 缓存管理器创建器，注入配置、连接工厂及各类定制器。
   *
   * @param properties Redis 缓存配置属性
   * @param factory Redis 连接工厂
   * @param redisNamedCacheConfigurationCustomizers 缓存配置定制器提供者
   * @param redisNamedCacheManagerCustomizers 缓存管理器定制器提供者
   * @param genericJacksonJsonRedisSerializer JSON 值序列化器
   * @return Redis 缓存管理器创建器
   */
  @Bean
  RedisCacheManagerCreator redisCacheManagerCreator(
      RedisCacheToolkitProperties properties,
      RedisConnectionFactory factory,
      ObjectProvider<RedisNamedCacheConfigurationCustomizer>
          redisNamedCacheConfigurationCustomizers,
      ObjectProvider<RedisNamedCacheManagerCustomizer> redisNamedCacheManagerCustomizers,
      GenericJacksonJsonRedisSerializer genericJacksonJsonRedisSerializer) {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Cache Manager Creator");
    return new RedisCacheManagerCreator(
        properties,
        factory,
        redisNamedCacheConfigurationCustomizers.orderedStream().toList(),
        redisNamedCacheManagerCustomizers.orderedStream().toList(),
        genericJacksonJsonRedisSerializer);
  }

  /**
   * 创建基于统一 ObjectMapper 的 JSON Redis 序列化器。
   *
   * @param objectMapperCreator ObjectMapper 创建器
   * @return JSON Redis 序列化器
   */
  @Bean
  public GenericJacksonJsonRedisSerializer genericJacksonJsonRedisSerializer(
      ObjectMapperCreator objectMapperCreator) {
    log.trace("[TOOLKIT-CACHE-REDIS] Generic Jackson Json Redis Serializer");
    return new GenericJacksonJsonRedisSerializer(objectMapperCreator.getInstance());
  }

  /**
   * 创建并初始化 Redis 模板装饰器，配置键前缀序列化与 JSON 值序列化。
   *
   * @param redisConnectionFactory Redis 连接工厂
   * @param properties Redis 缓存配置属性
   * @param genericJacksonJsonRedisSerializer JSON 值序列化器
   * @return Redis 模板装饰器单例
   */
  @Bean
  RedisTemplateDecorator redisTemplateDecorator(
      RedisConnectionFactory redisConnectionFactory,
      RedisCacheToolkitProperties properties,
      GenericJacksonJsonRedisSerializer genericJacksonJsonRedisSerializer) {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Template Decorator");

    ToolkitKeySerializer serializer = new ToolkitKeySerializer(properties.getTemplateKeyPrefix());
    StringRedisTemplate stringRedisTemplate = new StringRedisTemplate(redisConnectionFactory);
    stringRedisTemplate.setDefaultSerializer(serializer);
    stringRedisTemplate.setKeySerializer(serializer);
    stringRedisTemplate.setHashKeySerializer(serializer);

    RedisTemplate<Object, Object> redisTemplate = new RedisTemplate<>();
    redisTemplate.setDefaultSerializer(serializer);
    redisTemplate.setConnectionFactory(redisConnectionFactory);
    redisTemplate.setKeySerializer(serializer);
    redisTemplate.setValueSerializer(genericJacksonJsonRedisSerializer);
    redisTemplate.setHashKeySerializer(serializer);
    redisTemplate.setHashValueSerializer(genericJacksonJsonRedisSerializer);

    RedisTemplateDecorator.instance.setRedisTemplate(redisTemplate);
    RedisTemplateDecorator.instance.setStringRedisTemplate(stringRedisTemplate);
    return RedisTemplateDecorator.instance;
  }

  /**
   * 创建 Redis 脚本执行器。
   *
   * @param redisTemplateDecorator Redis 模板装饰器
   * @return Redis 脚本执行器
   */
  @Bean
  RedisScriptExecutor redisScriptExecutor(RedisTemplateDecorator redisTemplateDecorator) {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Script Executor");
    return new RedisScriptExecutor(redisTemplateDecorator);
  }

  /**
   * 创建 Redis 分布式锁服务并注入脚本执行器。
   *
   * @param redisScriptExecutor Redis 脚本执行器
   * @return Redis 分布式锁服务单例
   */
  @Bean
  RedisLockService redisLockService(RedisScriptExecutor redisScriptExecutor) {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Lock Service");
    RedisLockService.instance.setRedisScriptExecutor(redisScriptExecutor);
    return RedisLockService.instance;
  }

  /**
   * 创建 Redis 分布式锁切面。
   *
   * @param spelMethodBasedExpressionEvaluator SpEL 表达式求值器
   * @param redisLockService Redis 分布式锁服务
   * @return 分布式锁切面
   */
  @Bean
  RedisLockableAspect redisLockableAspect(
      SpelMethodBasedExpressionEvaluator spelMethodBasedExpressionEvaluator,
      RedisLockService redisLockService) {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Lockable Aspect");
    return new RedisLockableAspect(spelMethodBasedExpressionEvaluator, redisLockService);
  }

  /**
   * 当前缓存类型为 Redis 时注册命名缓存管理器。
   *
   * @param redisCacheManagerCreator Redis 缓存管理器创建器
   * @return Redis 命名缓存管理器
   */
  @Bean
  @ConditionalOnRedisCacheType
  RedisNamedCacheManager redisNamedCacheManager(RedisCacheManagerCreator redisCacheManagerCreator) {
    log.trace("[TOOLKIT-CACHE-REDIS] Redis Named Cache Manager");
    return redisCacheManagerCreator.getInstance();
  }
}
