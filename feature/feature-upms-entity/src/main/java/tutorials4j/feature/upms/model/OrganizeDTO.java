package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tutorials4j.feature.upms.entity.OrganizeCategory;

/**
 * 组织创建或更新参数，包含父级组织、名称、编码、排序值及分类。
 *
 * @author Yun Jiao
 */
@Data
public class OrganizeDTO {
  /** 父级组织标识 */
  private String parentId;

  /** 组织名称 */
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 组织简称 */
  private String shortName;

  /** 组织编码 */
  @NotBlank(message = "代码是必须的")
  private String code;

  /** 排序值 */
  @NotNull(message = "序号是必须的")
  private Integer ordered;

  /** 组织分类 */
  @NotNull(message = "分类是必须的")
  private OrganizeCategory category;
}
