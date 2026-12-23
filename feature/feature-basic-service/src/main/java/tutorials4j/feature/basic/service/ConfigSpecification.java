package tutorials4j.feature.basic.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.basic.entity.ConfigEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 系统配置实体 JPA 查询条件构造工具，提供按名称、键、描述、分类和启用状态过滤的条件。
 *
 * @author Yun Jiao
 */
public class ConfigSpecification {

  /**
   * 构造按配置名称模糊匹配的查询条件。
   *
   * @param name 配置名称关键字，为空白时该条件不生效
   * @return 名称模糊匹配条件
   */
  public static Specification<ConfigEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 构造按配置键模糊匹配的查询条件。
   *
   * @param key 配置键关键字，为空白时该条件不生效
   * @return 配置键模糊匹配条件
   */
  public static Specification<ConfigEntity> keyLike(String key) {
    return (root, query, cb) ->
        StringUtils.isBlank(key) ? null : cb.like(root.get("key"), like(key));
  }

  /**
   * 构造按配置描述模糊匹配的查询条件。
   *
   * @param description 描述关键字，为空白时该条件不生效
   * @return 描述模糊匹配条件
   */
  public static Specification<ConfigEntity> descriptionLike(String description) {
    return (root, query, cb) ->
        StringUtils.isBlank(description)
            ? null
            : cb.like(root.get("description"), like(description));
  }

  /**
   * 构造按配置分类模糊匹配的查询条件，实现使用 like 进行匹配。
   *
   * @param category 配置分类关键字，为空白时该条件不生效
   * @return 分类模糊匹配条件
   */
  public static Specification<ConfigEntity> categoryEqual(String category) {
    return (root, query, cb) ->
        StringUtils.isBlank(category) ? null : cb.like(root.get("category"), like(category));
  }

  /**
   * 构造按启用状态精确匹配的查询条件。
   *
   * @param enabled 启用状态，为 null 时该条件不生效
   * @return 启用状态匹配条件
   */
  public static Specification<ConfigEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }
}
