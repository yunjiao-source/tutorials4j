package tutorials4j.feature.basic.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 配置创建参数，在配置更新参数的基础上增加配置编码与保留标记。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
public class ConfigCreateDTO extends ConfigUpdateDTO {
  /** 配置编码 */
  @NotBlank(message = "关键字是必须的")
  private String code;

  /** 数据保留标记 */
  private YesNoEnum reserved;
}
