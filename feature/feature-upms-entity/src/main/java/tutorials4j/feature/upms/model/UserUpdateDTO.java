package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "用户更新参数，包含姓名、所属组织、个人资料、时区与语言设置及账户状态；服务按整体复制方式更新，未提供的可选字段会被置为 null。")
public class UserUpdateDTO {

  /** 姓名 */
  @NotBlank(message = "名称是必须的")
  @Schema(description = "姓名，必填", example = "系统管理员", requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 所属组织标识 */
  @NotBlank(message = "组织是必须的")
  @Schema(
      description = "所属组织标识，必填",
      example = "2113162438353489999",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String organizeId;

  /** 昵称 */
  @Schema(description = "昵称", example = "admin")
  private String nickname;

  /** 手机号码 */
  @Schema(description = "手机号码", example = "13800000000")
  private String phoneNumber;

  /** 头像 */
  @Schema(description = "头像地址", example = "https://example.com/avatar.png")
  private String avatar;

  /** 邮箱 */
  @Schema(description = "邮箱", example = "admin@example.com")
  private String email;

  /** 个人简介 */
  @Schema(description = "个人简介", example = "系统管理员")
  private String profile;

  /** 个人网站 */
  @Schema(description = "个人网站", example = "https://example.com")
  private String website;

  /** 性别 */
  @Schema(description = "性别，取值为 male 或 female", example = "male")
  private GenderEnum gender;

  /** 生日 */
  @Schema(description = "生日（ISO-8601 日期）", example = "1990-01-01")
  private LocalDate birthdate;

  /** 账户过期时间 */
  @Schema(description = "账户过期时间（ISO-8601 时间）", example = "2099-01-20T01:15:13Z")
  private Instant accountExpireAt;

  /** 密码过期时间 */
  @Schema(description = "密码过期时间（ISO-8601 时间）", example = "2099-01-20T01:15:13Z")
  private Instant credentialsExpireAt;

  /** 时区 */
  @Schema(description = "时区，例如 Asia/Shanghai", example = "Asia/Shanghai")
  private ZoneId zoneInfo;

  /** 区域设置 */
  @Schema(description = "区域设置，例如 zh-CN", example = "zh-CN")
  private Locale localeInfo;

  /** 账户状态 */
  @Schema(description = "账户状态，取值为 active、disabled、locked 或 expired", example = "active")
  private UserStatus status;
}
