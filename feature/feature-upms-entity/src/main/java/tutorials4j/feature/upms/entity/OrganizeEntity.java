package tutorials4j.feature.upms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织机构实体，对应表 upms_organize，以父级关系组织公司与部门，并在持久化时维护完整名称。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Entity
@Table(
    name = "upms_organize",
    indexes = {@Index(name = "upms_organize_idx1", columnList = "parent_id")})
public class OrganizeEntity extends UpmsEntity {
  /** 父级组织标识 */
  @Column(name = "parent_id", insertable = false, updatable = false)
  private String parentId;

  /** 父级组织 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "upms_organize_fk1"))
  private OrganizeEntity parent;

  /** 组织名称 */
  @Column private String name;

  /** 组织简称 */
  @Column private String shortName;

  /** 组织编码 */
  @Column private String code;

  /** 组织分类 */
  @Column
  @Enumerated(EnumType.STRING)
  private OrganizeCategory category;

  /** 排序值 */
  @Column private Integer ordered;

  /** 完整名称，由父级完整名称与当前名称拼接而成 */
  @Column private String fullName;

  /** 子级组织列表，按排序值升序 */
  @OneToMany(mappedBy = "parent")
  @OrderBy("ordered ASC")
  private List<OrganizeEntity> children = new ArrayList<>();

  /** 关联角色集合 */
  @ManyToMany(mappedBy = "organizes")
  private Set<RoleEntity> roles = new HashSet<>();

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

  /** 根据父级完整名称与当前名称计算并设置当前组织的完整名称。 */
  protected void setFullNameDefault() {
    if (parent != null) {
      fullName = parent.getFullName() + "/" + name;
    } else {
      fullName = name;
    }
  }
}
