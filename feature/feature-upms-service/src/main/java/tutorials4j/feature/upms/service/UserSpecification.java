package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.toolkit.core.model.GenderEnum;
import tutorials4j.toolkit.core.model.UserStatus;

/**
 * 用户实体 Specification 工厂，提供名称、性别、状态及过期时间等查询条件。
 *
 * @author Yun Jiao
 */
public class UserSpecification {
  /**
   * 按名称模糊匹配用户。
   *
   * @param name 用户名称
   * @return 查询条件
   */
  public static Specification<UserEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 按性别精确匹配用户。
   *
   * @param gender 性别
   * @return 查询条件
   */
  public static Specification<UserEntity> genderEqual(GenderEnum gender) {
    return (root, query, cb) -> gender == null ? null : cb.equal(root.get("gender"), gender);
  }

  /**
   * 按状态集合匹配用户。
   *
   * @param allStatus 用户状态集合
   * @return 查询条件
   */
  public static Specification<UserEntity> statusIn(Collection<UserStatus> allStatus) {
    return (root, query, cb) -> allStatus == null ? null : cb.in(root.get("status").in(allStatus));
  }

  /**
   * 匹配账号过期时间不晚于当前时间加指定时长的用户。
   *
   * @param accountExpire 时长
   * @return 查询条件
   */
  public static Specification<UserEntity> accountExpireAt(Duration accountExpire) {
    return (root, query, cb) ->
        accountExpire == null
            ? null
            : cb.lessThanOrEqualTo(root.get("accountExpireAt"), Instant.now().plus(accountExpire));
  }

  /**
   * 匹配凭据过期时间不晚于当前时间加指定时长的用户。
   *
   * @param credentialsExpire 时长
   * @return 查询条件
   */
  public static Specification<UserEntity> credentialsExpireAt(Duration credentialsExpire) {
    return (root, query, cb) ->
        credentialsExpire == null
            ? null
            : cb.lessThanOrEqualTo(
                root.get("credentialsExpireAt"), Instant.now().plus(credentialsExpire));
  }
}
