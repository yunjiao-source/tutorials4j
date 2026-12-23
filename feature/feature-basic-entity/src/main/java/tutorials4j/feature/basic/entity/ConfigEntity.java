package tutorials4j.feature.basic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统配置实体，对应表 basic_config，保存配置名称、编码、值、分类等配置项。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Entity
@Table(
    name = "basic_config",
    indexes = {
      @Index(name = "basic_config_idx1", columnList = "code"),
      @Index(name = "basic_config_idx2", columnList = "category")
    })
public class ConfigEntity extends BasicEntity {
  /** 配置名称 */
  @Column private String name;

  /** 配置编码 */
  @Column private String code;

  /** 配置值 */
  @Column private String value;

  /** 配置分类 */
  @Column private String category;

  /** 配置描述 */
  @Column private String description;
}
