package tutorials4j.feature.basic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典类型实体，对应表 basic_dict_type，支持树形字典类型，并在持久化时维护完整名称。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Entity
@Table(
    name = "basic_dict_type",
    indexes = {@Index(name = "basic_dict_type_idx1", columnList = "parent_id")},
    uniqueConstraints = {@UniqueConstraint(name = "basic_dict_type_uni1", columnNames = "code")})
public class DictTypeEntity extends BasicEntity {
  /** 父级字典类型标识 */
  @Column(name = "parent_id", insertable = false, updatable = false)
  private String parentId;

  /** 父级字典类型 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "basic_dict_type_fk1"))
  private DictTypeEntity parent;

  /** 字典类型名称 */
  @Column private String name;

  /** 字典类型编码 */
  @Column private String code;

  /** 是否为树形字典类型 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum isTree;

  /** 字典类型描述 */
  @Column private String description;

  /** 排序值 */
  @Column private Integer ordered;

  /** 完整名称，由父级完整名称与当前名称拼接而成 */
  @Column private String fullName;

  /** 子级字典类型列表，按排序值升序 */
  @OneToMany(mappedBy = "parent")
  @OrderBy("ordered ASC")
  private List<DictTypeEntity> children = new ArrayList<>();

  /** 字典类型下的字典数据列表，按排序值升序 */
  @OneToMany(mappedBy = "dictType")
  @OrderBy("ordered ASC")
  private List<DictDataEntity> dictDataList = new ArrayList<>();

  /** 持久化前回调，填充默认启用状态并更新完整名称。 */
  @Override
  protected void prePersist() {
    super.prePersist();
    setFullNameDefault();
  }

  /** 更新前回调，更新完整名称。 */
  @Override
  protected void preUpdate() {
    super.preUpdate();
    setFullNameDefault();
  }

  /** 根据父级完整名称计算并设置当前字典类型的完整名称。 */
  protected void setFullNameDefault() {
    if (parent != null) {
      fullName = parent.getFullName() + "/" + name;
    } else {
      fullName = name;
    }
  }
}
