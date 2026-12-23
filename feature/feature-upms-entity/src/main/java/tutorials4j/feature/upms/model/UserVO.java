package tutorials4j.feature.upms.model;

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
public class UserVO extends BaseVO<String> {
  /** 所属组织标识 */
  private String organizeId;

  /** 用户名 */
  private String username;

  /** 姓名 */
  private String name;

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

  /** 数据保留标记 */
  private YesNoEnum reserved;

  /** 所属组织 */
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
