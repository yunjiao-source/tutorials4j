package tutorials4j.toolkit.core.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户模型。
 *
 * <p>描述用户的账号、资料、状态与时间信息，相等性仅依据用户 ID 判断。
 *
 * @author YunJiao Yang
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserModel {
  /** 用户 ID，参与相等性判断 */
  @EqualsAndHashCode.Include private String userId;

  /** 用户名 */
  private String username;

  /** 密码 */
  private String password;

  /** 姓名 */
  private String name;

  /** 昵称 */
  private String nickname;

  /** 手机号 */
  private String phoneNumber;

  /** 头像地址 */
  private String avatar;

  /** 电子邮箱 */
  private String email;

  /** 个人主页地址 */
  private String profile;

  /** 个人网站地址 */
  private String website;

  /** 性别 */
  private GenderEnum gender;

  /** 出生日期 */
  private LocalDate birthdate;

  /** 账号过期时间 */
  private Instant accountExpireAt;

  /** 凭证过期时间 */
  private Instant credentialsExpireAt;

  /** 时区 */
  private ZoneId zoneInfo;

  /** 语言区域 */
  private Locale localeInfo;

  /** 用户状态 */
  private UserStatus status;

  /** 创建时间 */
  private Instant createdDate;

  /** 最后修改时间 */
  private Instant lastModifiedDate;
}
