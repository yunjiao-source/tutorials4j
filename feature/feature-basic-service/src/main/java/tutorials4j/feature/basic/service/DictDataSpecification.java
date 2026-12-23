package tutorials4j.feature.basic.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.basic.entity.DictDataEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典数据实体 JPA 查询条件构造工具，提供按根节点、父节点、所属字典类型、启用状态、名称、编码和描述过滤的条件。
 *
 * @author Yun Jiao
 */
public class DictDataSpecification {
  /**
   * 构造仅匹配根节点字典数据的查询条件。
   *
   * @return 根节点匹配条件
   */
  public static Specification<DictDataEntity> allRoot() {
    return (root, query, cb) -> cb.isNull(root.get("parent"));
  }

  /**
   * 构造按父节点主键精确匹配的查询条件。
   *
   * @param parentId 父节点主键，为空白时该条件不生效
   * @return 父节点匹配条件
   */
  public static Specification<DictDataEntity> parentIdEqual(String parentId) {
    return (root, query, cb) ->
        StringUtils.isBlank(parentId) ? null : cb.equal(root.get("parentId"), parentId);
  }

  /**
   * 构造按所属字典类型主键精确匹配的查询条件。
   *
   * @param dictTypeId 字典类型主键，为空白时该条件不生效
   * @return 所属字典类型匹配条件
   */
  public static Specification<DictDataEntity> dictTypeIdEqual(String dictTypeId) {
    return (root, query, cb) ->
        StringUtils.isBlank(dictTypeId) ? null : cb.equal(root.get("dictTypeId"), dictTypeId);
  }

  /**
   * 构造按启用状态精确匹配的查询条件。
   *
   * @param enabled 启用状态，为 null 时该条件不生效
   * @return 启用状态匹配条件
   */
  public static Specification<DictDataEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }

  /**
   * 构造按字典数据名称模糊匹配的查询条件。
   *
   * @param name 名称关键字，为空白时该条件不生效
   * @return 名称模糊匹配条件
   */
  public static Specification<DictDataEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 构造按字典数据编码精确匹配的查询条件。
   *
   * @param code 字典数据编码，为空白时该条件不生效
   * @return 编码精确匹配条件
   */
  public static Specification<DictDataEntity> codeEqual(String code) {
    return (root, query, cb) -> StringUtils.isBlank(code) ? null : cb.equal(root.get("code"), code);
  }

  /**
   * 构造按字典数据描述模糊匹配的查询条件。
   *
   * @param description 描述关键字，为空白时该条件不生效
   * @return 描述模糊匹配条件
   */
  public static Specification<DictDataEntity> descriptionLike(String description) {
    return (root, query, cb) ->
        StringUtils.isBlank(description)
            ? null
            : cb.like(root.get("description"), like(description));
  }
}
