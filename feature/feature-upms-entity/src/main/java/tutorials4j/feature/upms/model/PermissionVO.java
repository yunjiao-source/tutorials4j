package tutorials4j.feature.upms.model;

import java.util.Collection;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.PermissionEntity;

/**
 * 权限视图对象，用于返回权限信息，并提供从实体转换的方法。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
public class PermissionVO extends UpmsVO {
  /** 权限编码 */
  private String code;

  /** 权限名称 */
  private String name;

  /** 权限描述 */
  private String description;

  /**
   * 将权限实体转换为权限视图对象。
   *
   * @param entity 权限实体
   * @return 权限视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static PermissionVO of(PermissionEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    PermissionVO vo = new PermissionVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将权限实体集合转换为权限视图对象列表。
   *
   * @param entities 权限实体集合
   * @return 权限视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<PermissionVO> of(Collection<PermissionEntity> entities) {
    Assert.notNull(entities, "entity must not be null");

    return entities.stream().map(PermissionVO::of).toList();
  }
}
