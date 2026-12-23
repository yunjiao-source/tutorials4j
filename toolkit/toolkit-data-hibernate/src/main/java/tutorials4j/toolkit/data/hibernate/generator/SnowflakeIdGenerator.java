package tutorials4j.toolkit.data.hibernate.generator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.hibernate.annotations.IdGeneratorType;

/**
 * 标注实体主键使用雪花算法生成 ID 的注解。
 *
 * <p>通过 {@link IdGeneratorType} 绑定 {@link SnowflakeIdentifierGenerator}，可标注在字段或 getter 方法上，支持
 * {@code Long} 与 {@code String} 类型的主键。
 *
 * @author YunJiao Yang
 */
@IdGeneratorType(SnowflakeIdentifierGenerator.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface SnowflakeIdGenerator {}
