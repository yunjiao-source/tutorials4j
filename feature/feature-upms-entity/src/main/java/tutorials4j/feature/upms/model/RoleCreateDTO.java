package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色创建参数，在角色更新参数的基础上增加角色编码。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class RoleCreateDTO extends RoleUpdateDTO {
  /** 角色编码 */
  @NotBlank(message = "代码是必须的")
  private String code;
}
