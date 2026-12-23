package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 权限更新参数，包含权限名称与描述。
 *
 * @author Yun Jiao
 */
@Data
public class PermissionUpdateDTO {

  /** 权限名称 */
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 权限描述 */
  private String description;
}
