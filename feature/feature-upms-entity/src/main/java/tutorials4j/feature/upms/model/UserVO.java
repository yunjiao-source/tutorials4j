package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.toolkit.core.model.GenderEnum;
import tutorials4j.toolkit.core.model.UserStatus;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.domain.BaseVO;

/**
 * 用户视图对象，用于返回用户信息，并提供从实体转换及携带所属组织的方法。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Schema(description = "用户视图对象，用于返回用户信息（不包含密码、角色集合与个人网站），并提供从实体转换及携带所属组织的方法。")
public class UserVO extends BaseVO<String> {
  /** 所属组织标识 */
  @Schema(description = "所属组织标识", example = "2113162438353489999")
  private String organizeId;

  /** 用户名 */
  @Schema(description = "用户名", example = "admin")
  private String username;

  /** 姓名 */
  @Schema(description = "姓名", example = "系统管理员")
  private String name;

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

  /** 数据保留标记 */
  @Schema(description = "数据保留标记；保留数据不可删除", example = "no")
  private YesNoEnum reserved;

  /** 所属组织 */
  @Schema(description = "所属组织；仅分页查询接口通过 UserVO.withOrganize 填充，其余接口该字段为 null")
  private OrganizeVO organize;

  /**
   * 将用户实体转换为用户视图对象。
   *
   * @param entity 用户实体
   * @return 用户视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static UserVO of(UserEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    UserVO vo = new UserVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将用户实体转换为用户视图对象，并填充其所属组织。
   *
   * @param entity 用户实体
   * @return 包含所属组织的用户视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static UserVO withOrganize(UserEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    UserVO vo = of(entity);
    if (entity.getOrganize() != null) {
      vo.setOrganize(OrganizeVO.of(entity.getOrganize()));
    }
    return vo;
  }
}
