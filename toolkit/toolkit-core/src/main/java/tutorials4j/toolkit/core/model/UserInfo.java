package tutorials4j.toolkit.core.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import lombok.Data;

/**
 * 用户信息。
 *
 * <p>以 OIDC 用户信息字段组织用户资料，可从 {@link UserModel} 填充基础资料字段。
 *
 * @author YunJiao Yang
 */
@Data
public class UserInfo {
  /** 用户唯一标识 */
  private String sub;

  /** 姓名 */
  private String name;

  /** 昵称 */
  private String nickname;

  /** 首选用户名 */
  private String preferred_username;

  /** 个人主页地址 */
  private String profile;

  /** 头像地址 */
  private String picture;

  /** 个人网站地址 */
  private String website;

  /** 电子邮箱 */
  private String email;

  /** 手机号 */
  private String phoneNumber;

  /** 性别 */
  private GenderEnum gender;

  /** 出生日期 */
  private LocalDate birthdate;

  /** 时区 */
  private ZoneId zoneInfo;

  /** 语言区域 */
  private Locale locale;

  /** 最后更新时间 */
  private Instant updated_at;

  /** 角色列表 */
  private List<String> roles;

  /**
   * 使用用户模型填充用户资料字段。
   *
   * @param userModel 用户模型
   */
  public void fillByProfile(UserModel userModel) {
    this.name = userModel.getName();
    this.nickname = userModel.getNickname();
    this.preferred_username = userModel.getUsername();
    this.profile = userModel.getProfile();
    this.picture = userModel.getAvatar();
    this.website = userModel.getWebsite();
    this.gender = userModel.getGender();
    this.birthdate = userModel.getBirthdate();
    this.zoneInfo = userModel.getZoneInfo();
    this.locale = userModel.getLocaleInfo();
    this.updated_at = userModel.getLastModifiedDate();
  }
}
