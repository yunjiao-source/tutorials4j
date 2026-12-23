package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 角色更新参数，包含角色名称、状态、描述及启用状态。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class RoleUpdateDTO {

  /** 角色名称 */
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 角色状态 */
  private YesNoEnum status;

  /** 角色描述 */
  private String description;

  /** 启用状态 */
  private YesNoEnum enabled;
}
