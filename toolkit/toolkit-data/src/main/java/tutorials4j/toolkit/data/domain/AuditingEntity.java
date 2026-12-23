package tutorials4j.toolkit.data.domain;

import java.time.Instant;

/**
 * 带审计字段的实体接口，提供创建人、创建时间、最后修改人与最后修改时间的访问。
 *
 * @author YunJiao Yang
 */
public interface AuditingEntity extends Entity {
  /**
   * 获取创建人。
   *
   * @return 创建人
   */
  String getCreatedBy();

  /**
   * 获取创建时间。
   *
   * @return 创建时间
   */
  Instant getCreatedDate();

  /**
   * 获取最后修改人。
   *
   * @return 最后修改人
   */
  String getLastModifiedBy();

  /**
   * 获取最后修改时间。
   *
   * @return 最后修改时间
   */
  Instant getLastModifiedDate();

  /**
   * 设置创建人。
   *
   * @param createdBy 创建人
   */
  void setCreatedBy(String createdBy);

  /**
   * 设置创建时间。
   *
   * @param createdDate 创建时间
   */
  void setCreatedDate(Instant createdDate);

  /**
   * 设置最后修改人。
   *
   * @param lastModifiedBy 最后修改人
   */
  void setLastModifiedBy(String lastModifiedBy);

  /**
   * 设置最后修改时间。
   *
   * @param lastModifiedDate 最后修改时间
   */
  void setLastModifiedDate(Instant lastModifiedDate);
}
