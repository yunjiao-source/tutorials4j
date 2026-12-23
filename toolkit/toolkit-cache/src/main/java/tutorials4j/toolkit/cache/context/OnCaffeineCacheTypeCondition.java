package tutorials4j.toolkit.cache.context;

import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;
import tutorials4j.toolkit.cache.CacheType;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * Caffeine 缓存类型条件，判断配置的缓存类型是否为 Caffeine。
 *
 * @author YunJiao Yang
 */
public class OnCaffeineCacheTypeCondition implements Condition {
  private final CacheType expected = CacheType.caffeine;

  /**
   * 判断当前配置的缓存类型是否为 Caffeine，未配置时默认为 Redis。
   *
   * @param context 条件上下文
   * @param metadata 注解元数据
   * @return 缓存类型为 Caffeine 时返回 {@code true}
   */
  @Override
  public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
    Environment env = context.getEnvironment();
    CacheType type =
        Binder.get(env)
            .bind(PropertyConsts.PROPERTY_TOOLKIT_CACHE + ".type", CacheType.class)
            .orElse(CacheType.redis); // 默认值
    return type == expected;
  }
}
