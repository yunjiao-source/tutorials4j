package tutorials4j.feature.basic.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.data.convert.MapAttributeConverter;

/**
 * 字典数据实体，对应表 basic_dict_data，支持通过父级形成树形结构，并在持久化时维护完整名称。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Entity
@Table(
    name = "basic_dict_data",
    indexes = {
      @Index(name = "basic_dict_data_idx1", columnList = "code"),
      @Index(name = "basic_dict_data_idx2", columnList = "parent_id"),
      @Index(name = "basic_dict_data_idx3", columnList = "dict_type_id")
    },
    uniqueConstraints = {
      @UniqueConstraint(name = "basic_dict_data_uni1", columnNames = "dict_type_id, code")
    })
public class DictDataEntity extends BasicEntity {
  /** 父级字典数据标识 */
  @Column(name = "parent_id", insertable = false, updatable = false)
  private String parentId;

  /** 父级字典数据 */
  @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
  @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "basic_dict_data_fk1"))
  private DictDataEntity parent;

  /** 字典数据名称 */
  @Column private String name;

  /** 字典数据编码 */
  @Column private String code;

  /** 字典数据描述 */
  @Column private String description;

  /** 排序值 */
  @Column private Integer ordered;

  /** 完整名称，由父级完整名称与当前名称拼接而成 */
  @Column private String fullName;

  /** 所属字典类型标识 */
  @Column(name = "dict_type_id", insertable = false, updatable = false)
  private String dictTypeId;

  /** 扩展 JSON 数据 */
  @Column
  @Convert(converter = MapAttributeConverter.class)
  private Map<String, String> jsonData = new HashMap<>();

  /** 子级字典数据列表，按排序值升序 */
  @OneToMany(mappedBy = "parent")
  @OrderBy("ordered ASC")
  private List<DictDataEntity> children = new ArrayList<>();

  /** 所属字典类型 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "dict_type_id", foreignKey = @ForeignKey(name = "basic_dict_data_fk2"))
  private DictTypeEntity dictType;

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

  /** 根据父级完整名称计算并设置当前数据的完整名称。 */
  protected void setFullNameDefault() {
    if (parent != null) {
      fullName = parent.getFullName() + "/" + name;
    } else {
      fullName = name;
    }
  }
}
