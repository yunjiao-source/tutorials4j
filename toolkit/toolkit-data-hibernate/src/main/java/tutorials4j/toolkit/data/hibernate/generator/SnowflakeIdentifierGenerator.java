package tutorials4j.toolkit.data.hibernate.generator;

import java.util.Properties;
import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.GeneratorCreationContext;
import org.hibernate.id.IdentifierGenerator;
import org.hibernate.mapping.PersistentClass;
import org.hibernate.mapping.Property;
import tutorials4j.toolkit.core.util.SnowflakeUtils;

/**
 * 基于雪花算法的 Hibernate 主键生成器。
 *
 * <p>根据主键属性的 Java 类型生成 {@code Long} 或 {@code String} 形式的雪花 ID，并在配置阶段校验主键类型。
 *
 * @author YunJiao Yang
 */
public class SnowflakeIdentifierGenerator implements IdentifierGenerator {
  private Class<?> javaIdType;

  /**
   * 读取主键属性类型并校验，仅支持 {@code Long} 与 {@code String}。
   *
   * @param creationContext 生成器创建上下文
   * @param parameters 生成器配置参数（当前未使用）
   * @throws HibernateException 主键类型不是 {@code Long} 或 {@code String} 时抛出
   */
  @Override
  public void configure(GeneratorCreationContext creationContext, Properties parameters) {
    PersistentClass entity = creationContext.getPersistentClass();

    // 主键属性
    Property idProperty = entity.getIdentifierProperty();

    // Hibernate Type
    org.hibernate.type.Type idType = idProperty.getType();

    // Java 类型
    javaIdType = idProperty.getType().getReturnedClass();

    if (!Long.class.equals(javaIdType) && !String.class.equals(javaIdType)) {
      throw new HibernateException(
          "雪花算法 ID 生成器仅支持 Long 或 String 类型的主键字段，当前类型为：" + idType.getName());
    }
  }

  /**
   * 生成主键值。
   *
   * @param sharedSessionContractImplementor 当前共享会话
   * @param owner 拥有该主键的实体对象
   * @return 主键为 {@code String} 类型时返回字符串雪花 ID，否则返回 {@code Long} 类型雪花 ID
   */
  @Override
  public Object generate(
      SharedSessionContractImplementor sharedSessionContractImplementor, Object owner) {
    if (String.class.equals(javaIdType)) {
      return SnowflakeUtils.nextIdStr();
    }
    return SnowflakeUtils.nextId();
  }
}
