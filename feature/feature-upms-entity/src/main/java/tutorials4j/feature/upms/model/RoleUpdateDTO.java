package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "角色更新参数，包含角色名称、状态、描述及启用状态；服务按整体复制方式更新，未提供的可选字段会被置为 null。")
public class RoleUpdateDTO {

  /** 角色名称 */
  @NotBlank(message = "名称是必须的")
  @Schema(description = "角色名称，必填", example = "管理员", requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 角色状态 */
  @Schema(description = "角色状态，取值为 yes 或 no；当前 RoleEntity 没有对应字段，服务复制时不会保存该值", example = "yes")
  private YesNoEnum status;

  /** 角色描述 */
  @Schema(description = "角色描述", example = "包含所有权限")
  private String description;

  /** 启用状态 */
  @Schema(description = "启用状态，取值为 yes 或 no；创建时未指定由持久化前回调默认填充 yes", example = "yes")
  private YesNoEnum enabled;
}
