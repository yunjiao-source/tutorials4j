package tutorials4j.feature.basic.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 配置更新参数，包含配置名称、值、分类、描述及启用状态。
 *
 * @author Yun Jiao
 */
@Data
public class ConfigUpdateDTO {
  /** 配置名称 */
  @NotBlank(message = "代码是必须的")
  private String name;

  /** 配置值 */
  private String value;

  /** 配置分类 */
  private String category;

  /** 配置描述 */
  private String description;

  /** 启用状态 */
  private YesNoEnum enabled;
}
