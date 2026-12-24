package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(
    description = "用户创建参数，在用户更新参数的基础上增加账号名、密码与保留标记；继承 UserUpdateDTO 的姓名、所属组织、个人资料、时区与语言设置及账户状态字段。")
public class UserCreateDTO extends UserUpdateDTO {
  /** 账号名 */
  @NotBlank(message = "账号名是必须的")
  @Schema(description = "账号名，必填", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
  private String username;

  /** 密码 */
  @Schema(description = "密码（明文）；为空时由服务随机生成 6 位字母密码，非空时加密后保存，接口不会返回密码", example = "P@ssw0rd")
  private String password;

  /** 数据保留标记 */
  @Schema(description = "数据保留标记；未指定时持久化前默认填充 no，保留数据不可删除", example = "no")
  private YesNoEnum reserved;
}
