package tutorials4j.feature.upms.entity;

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
 * UPMS 业务实体基类，为菜单、组织、角色、权限与客户端等实体提供启用状态与保留标记，并在持久化生命周期中维护默认值及删除约束。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@ToString(callSuper = true)
@MappedSuperclass
public class UpmsEntity extends BaseEntity<String> {
  /** 启用状态，持久化时默认为是 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum enabled;

  /** 数据保留标记，持久化时默认为否 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum reserved;

  /** 持久化前回调，为未设置的启用状态与保留标记填充默认值。 */
  @Override
  protected void prePersist() {
    if (enabled == null) {
      enabled = YesNoEnum.yes;
    }

    if (reserved == null) {
      reserved = YesNoEnum.no;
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
          .param("className", getClass().getName());
    }
  }
}
