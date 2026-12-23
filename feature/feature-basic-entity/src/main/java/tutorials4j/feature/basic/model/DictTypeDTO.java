package tutorials4j.feature.basic.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典类型创建或更新参数。
 *
 * @author Yun Jiao
 */
@Data
public class DictTypeDTO {
  /** 父级字典类型标识 */
  private String parentId;

  /** 字典类型名称 */
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 字典类型编码 */
  @NotBlank(message = "代码是必须的")
  private String code;

  /** 是否为树形字典类型 */
  @NotNull(message = "是否树是必须的")
  private YesNoEnum isTree;

  /** 字典类型描述 */
  private String description;

  /** 排序值 */
  private Integer ordered;
}
