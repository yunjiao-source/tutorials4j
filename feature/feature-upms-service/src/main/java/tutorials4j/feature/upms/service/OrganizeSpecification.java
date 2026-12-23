package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.util.Collection;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.upms.entity.OrganizeEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 组织实体 Specification 工厂，提供根组织、父级、名称及启用状态等查询条件。
 *
 * @author Yun Jiao
 */
public class OrganizeSpecification {
  /**
   * 匹配根组织（无父组织）。
   *
   * @return 查询条件
   */
  public static Specification<OrganizeEntity> allRoot() {
    return (root, query, cb) -> cb.isNull(root.get("parent"));
  }

  /**
   * 按父组织主键精确匹配。
   *
   * @param parentId 父组织主键
   * @return 查询条件
   */
  public static Specification<OrganizeEntity> parentIdEqual(String parentId) {
    return (root, query, cb) ->
        StringUtils.isBlank(parentId) ? null : cb.equal(root.get("parentId"), parentId);
  }

  /**
   * 按启用状态精确匹配组织。
   *
   * @param enabled 启用状态
   * @return 查询条件
   */
  public static Specification<OrganizeEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }

  /**
   * 按组织名称模糊匹配。
   *
   * @param name 组织名称
   * @return 查询条件
   */
  public static Specification<OrganizeEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 匹配启用状态属于指定集合的组织。
   *
   * @param allEnabled 启用状态集合
   * @return 查询条件
   */
  public static Specification<OrganizeEntity> enabledIn(Collection<YesNoEnum> allEnabled) {
    return (root, query, cb) ->
        allEnabled == null ? null : cb.in(root.get("enabled").in(allEnabled));
  }
}
