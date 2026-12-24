package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典类型创建或更新参数。
 *
 * @author Yun Jiao
 */
@Schema(description = "字典类型创建或更新参数。")
@Data
public class DictTypeDTO {
  /** 父级字典类型标识 */
  @Schema(description = "父级字典类型标识，空表示根节点；创建时若非空会按该标识查询并关联父节点，更新时不会重新关联", example = "2000")
  private String parentId;

  /** 字典类型名称 */
  @NotBlank(message = "名称是必须的")
  @Schema(description = "字典类型名称，必填", example = "性别", requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 字典类型编码 */
  @NotBlank(message = "代码是必须的")
  @Schema(
      description = "字典类型编码，必填；全局唯一",
      example = "gender",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String code;

  /** 是否为树形字典类型 */
  @NotNull(message = "是否树是必须的")
  @Schema(
      description = "是否为树形字典类型，必填，取值 yes/no",
      example = "no",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private YesNoEnum isTree;

  /** 字典类型描述 */
  @Schema(description = "字典类型描述", example = "性别字典")
  private String description;

  /** 排序值 */
  @Schema(description = "排序值", example = "1")
  private Integer ordered;
}
