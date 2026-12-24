package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 权限创建参数，在权限更新参数的基础上增加权限编码。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Schema(description = "权限创建参数，在权限更新参数的基础上增加权限编码；继承 PermissionUpdateDTO 的权限名称与描述字段。")
public class PermissionCreateDTO extends PermissionUpdateDTO {
  /** 权限编码 */
  @NotBlank(message = "代码是必须的")
  @Schema(
      description = "权限编码，必填",
      example = "system:user:read",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String code;
}
