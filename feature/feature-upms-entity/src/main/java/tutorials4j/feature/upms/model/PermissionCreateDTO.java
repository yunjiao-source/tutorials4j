package tutorials4j.feature.upms.model;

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
public class PermissionCreateDTO extends PermissionUpdateDTO {
  /** 权限编码 */
  @NotBlank(message = "代码是必须的")
  private String code;
}
