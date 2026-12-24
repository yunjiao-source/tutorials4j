package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 配置更新参数，包含配置名称、值、分类、描述及启用状态。
 *
 * @author Yun Jiao
 */
@Schema(description = "配置更新参数，包含配置名称、值、分类、描述及启用状态；不含配置编码，编码不可通过更新接口修改。")
@Data
public class ConfigUpdateDTO {
  /** 配置名称 */
  @NotBlank(message = "代码是必须的")
  @Schema(description = "配置名称，必填", example = "站点名称", requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 配置值 */
  @Schema(description = "配置值", example = "Tutorials4j")
  private String value;

  /** 配置分类 */
  @Schema(description = "配置分类", example = "site")
  private String category;

  /** 配置描述 */
  @Schema(description = "配置描述", example = "站点显示名称")
  private String description;

  /** 启用状态 */
  @Schema(description = "启用状态，取值 yes/no", example = "yes")
  private YesNoEnum enabled;
}
