package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "角色创建参数，在角色更新参数的基础上增加角色编码；继承 RoleUpdateDTO 的角色名称、状态、描述及启用状态字段。")
public class RoleCreateDTO extends RoleUpdateDTO {
  /** 角色编码 */
  @NotBlank(message = "代码是必须的")
  @Schema(description = "角色编码，必填", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
  private String code;
}
