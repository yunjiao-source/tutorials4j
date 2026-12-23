package tutorials4j.toolkit.data.hibernate.domain;

import com.google.common.base.Objects;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import java.io.Serializable;
import lombok.ToString;
import tutorials4j.toolkit.data.domain.IdEntity;
import tutorials4j.toolkit.data.hibernate.generator.SnowflakeIdGenerator;

/**
 * 仅包含雪花算法主键的实体基类。
 *
 * <p>作为 JPA 映射父类，统一声明主键字段并实现主键访问，同时基于主键提供实体相等性与哈希值计算。
 *
 * @param <ID> 主键类型
 * @author YunJiao Yang
 */
@ToString
@MappedSuperclass
public class BaseIdEntity<ID extends Serializable> implements IdEntity<ID> {
  /** 主键，由雪花算法自动生成。 */
  @Id @SnowflakeIdGenerator private ID id;

  /**
   * 获取主键。
   *
   * @return 主键，新建实体可能为 {@code null}
   */
  @Override
  public ID getId() {
    return id;
  }

  /**
   * 设置主键。
   *
   * @param id 主键
   */
  @Override
  public void setId(ID id) {
    this.id = id;
  }

  /**
   * 基于主键判断两个实体是否相等，仅比较类型与主键值。
   *
   * @param o 待比较的对象
   * @return 类型相同且主键相同的非空主键实体返回 {@code true}，否则返回 {@code false}
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BaseIdEntity<?> that = (BaseIdEntity<?>) o;
    return id != null && Objects.equal(id, that.id);
  }

  /**
   * 基于主键计算哈希值。
   *
   * @return 主键的哈希值；主键为 {@code null} 时返回对象身份哈希值
   */
  @Override
  public int hashCode() {
    return id != null ? Objects.hashCode(id) : System.identityHashCode(this);
  }

  /** 持久化新实体前调用的回调钩子，默认不做任何处理。 */
  @PrePersist
  protected void prePersist() {}

  /** 更新实体前调用的回调钩子，默认不做任何处理。 */
  @PreUpdate
  protected void preUpdate() {}

  /** 删除实体前调用的回调钩子，默认不做任何处理。 */
  @PreRemove
  protected void preRemove() {}
}
