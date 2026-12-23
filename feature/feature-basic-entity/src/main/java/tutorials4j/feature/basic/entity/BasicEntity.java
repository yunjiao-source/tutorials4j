package tutorials4j.feature.basic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.exception.DataErrorCode;
import tutorials4j.toolkit.data.hibernate.domain.BaseEntity;

/**
 * 基础实体抽象类，为业务实体提供保留标记与启用状态，并在持久化生命周期中维护默认值和删除约束。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@ToString(callSuper = true)
@MappedSuperclass
public class BasicEntity extends BaseEntity<String> {

  /** 数据保留标记，持久化时默认为否 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum reserved;

  /** 启用状态，持久化时默认为是 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum enabled;

  /** 持久化前回调，为未设置的保留标记与启用状态填充默认值。 */
  @Override
  protected void prePersist() {
    super.prePersist();

    if (reserved == null) {
      reserved = YesNoEnum.no;
    }

    if (enabled == null) {
      enabled = YesNoEnum.yes;
    }
  }

  /**
   * 删除前回调，禁止删除已标记为保留的数据。
   *
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 数据被标记为保留时抛出
   */
  @Override
  protected void preRemove() {
    super.preRemove();

    if (YesNoEnum.isTrue(reserved)) {
      throw DataErrorCode.RESERVED_DATA_CAN_NOT_REMOVE
          .throwed()
          .param("class", this.getClass().getName());
    }
  }
}
