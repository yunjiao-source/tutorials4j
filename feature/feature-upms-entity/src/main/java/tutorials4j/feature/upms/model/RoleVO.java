package tutorials4j.feature.upms.model;

import java.util.Collection;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.RoleEntity;

/**
 * 角色视图对象，用于返回角色信息，并提供从实体转换的方法。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
public class RoleVO extends UpmsVO {
  /** 角色编码 */
  private String code;

  /** 角色名称 */
  private String name;

  /** 角色描述 */
  private String description;

  /**
   * 将角色实体转换为角色视图对象。
   *
   * @param entity 角色实体
   * @return 角色视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static RoleVO of(RoleEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    RoleVO vo = new RoleVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将角色实体集合转换为角色视图对象列表。
   *
   * @param entities 角色实体集合
   * @return 角色视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<RoleVO> of(Collection<RoleEntity> entities) {
    Assert.notNull(entities, "entity must not be null");

    return entities.stream().map(RoleVO::of).toList();
  }
}
