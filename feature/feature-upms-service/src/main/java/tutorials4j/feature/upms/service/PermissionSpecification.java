package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.upms.entity.PermissionEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 权限实体 Specification 工厂，提供名称、编码、描述、启用状态及保留标识等查询条件。
 *
 * @author Yun Jiao
 */
public class PermissionSpecification {
  /**
   * 按权限名称模糊匹配。
   *
   * @param name 权限名称
   * @return 查询条件
   */
  public static Specification<PermissionEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 按权限编码模糊匹配。
   *
   * @param code 权限编码
   * @return 查询条件
   */
  public static Specification<PermissionEntity> codeLike(String code) {
    return (root, query, cb) ->
        StringUtils.isBlank(code) ? null : cb.like(root.get("code"), like(code));
  }

  /**
   * 按权限描述模糊匹配。
   *
   * @param description 权限描述
   * @return 查询条件
   */
  public static Specification<PermissionEntity> descriptionLike(String description) {
    return (root, query, cb) ->
        StringUtils.isBlank(description)
            ? null
            : cb.like(root.get("description"), like(description));
  }

  /**
   * 按权限编码精确匹配。
   *
   * @param code 权限编码
   * @return 查询条件
   */
  public static Specification<PermissionEntity> codeEqual(String code) {
    return (root, query, cb) -> StringUtils.isBlank(code) ? null : cb.equal(root.get("code"), code);
  }

  /**
   * 按启用状态精确匹配权限。
   *
   * @param enabled 启用状态
   * @return 查询条件
   */
  public static Specification<PermissionEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }

  /**
   * 按保留标识精确匹配权限。
   *
   * @param reserved 保留标识
   * @return 查询条件
   */
  public static Specification<PermissionEntity> reservedEqual(YesNoEnum reserved) {
    return (root, query, cb) -> reserved == null ? null : cb.equal(root.get("reserved"), reserved);
  }
}
