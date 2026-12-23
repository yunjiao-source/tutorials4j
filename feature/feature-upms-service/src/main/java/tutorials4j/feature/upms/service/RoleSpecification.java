package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.time.Instant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 角色实体 Specification 工厂，提供编码、名称、描述、状态、保留标识及创建时间等查询条件。
 *
 * @author YunJiao Yang
 */
public class RoleSpecification {

  /**
   * 按角色编码模糊匹配。
   *
   * @param code 角色编码
   * @return 查询条件
   */
  public static Specification<RoleEntity> codeLike(String code) {
    return (root, query, cb) ->
        StringUtils.isBlank(code) ? null : cb.like(root.get("code"), like(code));
  }

  /**
   * 按角色名称模糊匹配。
   *
   * @param name 角色名称
   * @return 查询条件
   */
  public static Specification<RoleEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 按角色描述模糊匹配。
   *
   * @param description 角色描述
   * @return 查询条件
   */
  public static Specification<RoleEntity> descriptionLike(String description) {
    return (root, query, cb) ->
        StringUtils.isBlank(description)
            ? null
            : cb.like(root.get("description"), like(description));
  }

  /**
   * 按角色编码精确匹配。
   *
   * @param code 角色编码
   * @return 查询条件
   */
  public static Specification<RoleEntity> codeEqual(String code) {
    return (root, query, cb) -> StringUtils.isBlank(code) ? null : cb.equal(root.get("code"), code);
  }

  /**
   * 按启用状态精确匹配角色。
   *
   * @param enabled 启用状态
   * @return 查询条件
   */
  public static Specification<RoleEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }

  /**
   * 按保留标识精确匹配角色。
   *
   * @param reserved 保留标识
   * @return 查询条件
   */
  public static Specification<RoleEntity> reservedEqual(YesNoEnum reserved) {
    return (root, query, cb) -> reserved == null ? null : cb.equal(root.get("reserved"), reserved);
  }

  /**
   * 匹配创建时间不早于指定时间的角色。
   *
   * @param createdDateBegin 起始时间
   * @return 查询条件
   */
  public static Specification<RoleEntity> createdDateGte(Instant createdDateBegin) {
    return (root, query, cb) ->
        createdDateBegin == null
            ? null
            : cb.greaterThanOrEqualTo(root.get("createdDate"), createdDateBegin);
  }

  /**
   * 匹配创建时间不晚于指定时间的角色。
   *
   * @param createdDateEnd 结束时间
   * @return 查询条件
   */
  public static Specification<RoleEntity> createdDateLte(Instant createdDateEnd) {
    return (root, query, cb) ->
        createdDateEnd == null
            ? null
            : cb.lessThanOrEqualTo(root.get("createdDate"), createdDateEnd);
  }
}
