package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tutorials4j.feature.upms.entity.OrganizeCategory;

/**
 * 组织创建或更新参数，包含父级组织、名称、编码、排序值及分类。
 *
 * @author Yun Jiao
 */
@Schema(description = "组织创建或更新参数，包含父级组织、名称、简称、编码、排序值及分类；name、code、ordered、category 必填。")
@Data
public class OrganizeDTO {
  /** 父级组织标识 */
  @Schema(description = "父级组织标识；创建时非空则关联该父组织，空白时创建根组织", example = "1850000000000000000")
  private String parentId;

  /** 组织名称 */
  @Schema(description = "组织名称，必填", example = "研发部", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 组织简称 */
  @Schema(description = "组织简称", example = "研发")
  private String shortName;

  /** 组织编码 */
  @Schema(description = "组织编码，必填", example = "RD", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "代码是必须的")
  private String code;

  /** 排序值 */
  @Schema(description = "排序值，必填", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "序号是必须的")
  private Integer ordered;

  /** 组织分类 */
  @Schema(
      description = "组织分类：company-公司、department-部门",
      example = "department",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "分类是必须的")
  private OrganizeCategory category;
}
