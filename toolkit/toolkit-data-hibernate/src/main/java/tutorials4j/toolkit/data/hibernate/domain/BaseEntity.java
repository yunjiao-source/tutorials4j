package tutorials4j.toolkit.data.hibernate.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import java.io.Serializable;
import java.time.Instant;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import tutorials4j.toolkit.data.domain.AuditingEntity;
import tutorials4j.toolkit.data.domain.VersionEntity;

/**
 * 带主键、乐观锁与审计字段的实体基类。
 *
 * <p>作为 JPA 映射父类，提供由雪花算法生成的主键、基于版本号的乐观锁，以及创建人、创建时间、最后修改人、最后修改时间等审计字段， 并注册 {@link
 * AuditingEntityListener} 在持久化时自动填充审计信息。
 *
 * @param <ID> 主键类型
 * @author YunJiao Yang
 */
@ToString(callSuper = true)
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class BaseEntity<ID extends Serializable> extends BaseIdEntity<ID>
    implements VersionEntity, AuditingEntity {
  /** 乐观锁版本号，用于并发控制。 */
  @Version private Integer version;

  /** 创建时间，插入后不可更新。 */
  @Column(updatable = false)
  @CreatedDate
  private Instant createdDate = Instant.now();

  /** 最后修改时间。 */
  @Column @LastModifiedDate private Instant lastModifiedDate = Instant.now();

  /** 创建人。 */
  @Column(length = 36)
  @CreatedBy
  private String createdBy;

  /** 最后修改人。 */
  @Column(length = 36)
  @LastModifiedBy
  private String lastModifiedBy;

  /**
   * 获取创建人。
   *
   * @return 创建人
   */
  @Override
  public String getCreatedBy() {
    return createdBy;
  }

  /**
   * 获取创建时间。
   *
   * @return 创建时间
   */
  @Override
  public Instant getCreatedDate() {
    return createdDate;
  }

  /**
   * 获取最后修改人。
   *
   * @return 最后修改人
   */
  @Override
  public String getLastModifiedBy() {
    return lastModifiedBy;
  }

  /**
   * 获取最后修改时间。
   *
   * @return 最后修改时间
   */
  @Override
  public Instant getLastModifiedDate() {
    return lastModifiedDate;
  }

  /**
   * 设置创建人。
   *
   * @param createdBy 创建人
   */
  @Override
  public void setCreatedBy(String createdBy) {
    this.createdBy = createdBy;
  }

  /**
   * 设置创建时间。
   *
   * @param createdDate 创建时间
   */
  @Override
  public void setCreatedDate(Instant createdDate) {
    this.createdDate = createdDate;
  }

  /**
   * 设置最后修改人。
   *
   * @param lastModifiedBy 最后修改人
   */
  @Override
  public void setLastModifiedBy(String lastModifiedBy) {
    this.lastModifiedBy = lastModifiedBy;
  }

  /**
   * 设置最后修改时间。
   *
   * @param lastModifiedDate 最后修改时间
   */
  @Override
  public void setLastModifiedDate(Instant lastModifiedDate) {
    this.lastModifiedDate = lastModifiedDate;
  }

  /**
   * 获取乐观锁版本号。
   *
   * @return 版本号
   */
  @Override
  public Integer getVersion() {
    return version;
  }

  /**
   * 设置乐观锁版本号。
   *
   * @param version 版本号
   */
  @Override
  public void setVersion(Integer version) {
    this.version = version;
  }
}
