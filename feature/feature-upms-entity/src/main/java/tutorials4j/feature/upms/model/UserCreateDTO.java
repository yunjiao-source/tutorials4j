package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 用户创建参数，在用户更新参数的基础上增加账号名、密码与保留标记。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class UserCreateDTO extends UserUpdateDTO {
  /** 账号名 */
  @NotBlank(message = "账号名是必须的")
  private String username;

  /** 密码 */
  private String password;

  /** 数据保留标记 */
  private YesNoEnum reserved;
}
