package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 权限更新参数，包含权限名称与描述。
 *
 * @author Yun Jiao
 */
@Data
@Schema(description = "权限更新参数，包含权限名称与描述；服务按整体复制方式更新，未提供的可选字段会被置为 null。")
public class PermissionUpdateDTO {

  /** 权限名称 */
  @NotBlank(message = "名称是必须的")
  @Schema(description = "权限名称，必填", example = "查看用户", requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 权限描述 */
  @Schema(description = "权限描述", example = "允许查看用户列表与详情")
  private String description;
}
