package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.GenderEnum;
import tutorials4j.toolkit.core.model.UserStatus;

/**
 * 用户更新参数，包含姓名、所属组织、个人资料、时区与语言设置及账户状态。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class UserUpdateDTO {

  /** 姓名 */
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 所属组织标识 */
  @NotBlank(message = "组织是必须的")
  private String organizeId;

  /** 昵称 */
  private String nickname;

  /** 手机号码 */
  private String phoneNumber;

  /** 头像 */
  private String avatar;

  /** 邮箱 */
  private String email;

  /** 个人简介 */
  private String profile;

  /** 个人网站 */
  private String website;

  /** 性别 */
  private GenderEnum gender;

  /** 生日 */
  private LocalDate birthdate;

  /** 账户过期时间 */
  private Instant accountExpireAt;

  /** 密码过期时间 */
  private Instant credentialsExpireAt;

  /** 时区 */
  private ZoneId zoneInfo;

  /** 区域设置 */
  private Locale localeInfo;

  /** 账户状态 */
  private UserStatus status;
}
