package tutorials4j.feature.upms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限实体，对应表 upms_permission，保存权限编码、名称与描述，并维护与角色的关联关系。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
@Entity
@Table(
    name = "upms_permission",
    indexes = {@Index(name = "upms_permission_idx1", columnList = "code,enabled")},
    uniqueConstraints = {@UniqueConstraint(name = "upms_permission_uni0", columnNames = "code")})
public class PermissionEntity extends UpmsEntity {
  /** 权限编码 */
  @Column(nullable = false)
  private String code;

  /** 权限名称 */
  @Column private String name;

  /** 权限描述 */
  @Column private String description;

  /** 关联角色集合 */
  @ManyToMany(mappedBy = "permissions")
  private Set<RoleEntity> roles = new HashSet<>();
}
