package tutorials4j.toolkit.cache.context;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Conditional;

/**
 * 条件注解：仅当配置的缓存类型为 Caffeine 时生效。
 *
 * @author YunJiao Yang
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Conditional(OnCaffeineCacheTypeCondition.class)
public @interface ConditionalOnCaffeineCacheType {}
