package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.time.Instant;
import java.util.Collection;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.core.model.AuthStatus;
import tutorials4j.feature.upms.entity.AuthHistoryEntity;

/**
 * 认证历史实体 Specification 工厂，提供用户、认证状态及创建时间等查询条件。
 *
 * @author YunJiao Yang
 */
public class AuthHistorySpecification {

  /**
   * 按关联用户的姓名模糊匹配认证历史。
   *
   * @param userFullName 用户姓名
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> userFullNameLike(String userFullName) {
    return (root, query, cb) -> {
      if (StringUtils.isBlank(userFullName)) {
        return null;
      }
      return cb.like(root.get("user").get("name"), like(userFullName));
    };
  }

  /**
   * 按关联用户的用户名精确匹配认证历史。
   *
   * @param username 用户名
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> usernameEqual(String username) {
    return (root, query, cb) -> {
      if (StringUtils.isBlank(username)) {
        return null;
      }
      return cb.equal(root.get("user").get("username"), username);
    };
  }

  /**
   * 按关联用户的主键精确匹配认证历史。
   *
   * @param userId 用户主键
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> userIdEqual(String userId) {
    return (root, query, cb) -> userId == null ? null : cb.equal(root.get("user_id"), userId);
  }

  /**
   * 按认证状态精确匹配认证历史。
   *
   * @param authStatus 认证状态
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> authStatusEqual(AuthStatus authStatus) {
    return (root, query, cb) ->
        authStatus == null ? null : cb.equal(root.get("authStatus"), authStatus);
  }

  /**
   * 按认证状态集合匹配认证历史。
   *
   * @param authStatusSet 认证状态集合
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> authStatusIn(
      Collection<AuthStatus> authStatusSet) {
    return (root, query, cb) ->
        authStatusSet == null ? null : root.get("authStatus").in(authStatusSet);
  }

  /**
   * 匹配创建时间不早于指定时间的认证历史。
   *
   * @param createTimeBegin 起始时间
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> createdTimeGte(Instant createTimeBegin) {
    return (root, query, cb) ->
        createTimeBegin == null
            ? null
            : cb.greaterThanOrEqualTo(root.get("createdTime"), createTimeBegin);
  }

  /**
   * 匹配创建时间不晚于指定时间的认证历史。
   *
   * @param createTimeEnd 结束时间
   * @return 查询条件
   */
  public static Specification<AuthHistoryEntity> createdTimeLte(Instant createTimeEnd) {
    return (root, query, cb) ->
        createTimeEnd == null ? null : cb.lessThanOrEqualTo(root.get("createdTime"), createTimeEnd);
  }
}
