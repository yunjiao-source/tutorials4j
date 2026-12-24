package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 配置创建参数，在配置更新参数的基础上增加配置编码与保留标记。
 *
 * @author Yun Jiao
 */
@Schema(description = "配置创建参数，在配置更新参数的基础上增加配置编码与保留标记。")
@Getter
@Setter
public class ConfigCreateDTO extends ConfigUpdateDTO {
  /** 配置编码 */
  @NotBlank(message = "关键字是必须的")
  @Schema(
      description = "配置编码，必填；创建后不可通过更新接口修改",
      example = "site.name",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String code;

  /** 数据保留标记 */
  @Schema(description = "数据保留标记，取值 no/yes；为 yes 时数据不允许删除", example = "no")
  private YesNoEnum reserved;
}
