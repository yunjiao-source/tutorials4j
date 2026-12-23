package tutorials4j.feature.basic.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.basic.entity.ConfigEntity;

/**
 * 配置视图对象，用于返回系统配置信息，并提供从实体转换的方法。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
public class ConfigVO extends BasicVO {
  /** 配置名称 */
  private String name;

  /** 配置编码 */
  private String code;

  /** 配置值 */
  private String value;

  /** 配置分类 */
  private String category;

  /** 配置描述 */
  private String description;

  /**
   * 将配置实体转换为配置视图对象。
   *
   * @param entity 配置实体
   * @return 配置视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static ConfigVO of(ConfigEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    ConfigVO vo = new ConfigVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }
}
