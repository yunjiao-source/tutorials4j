package tutorials4j.feature.upms.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import java.util.Collection;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 菜单实体 Specification 工厂，提供菜单标识、父级、名称、路径、标题、启用状态及类型等查询条件。
 *
 * @author YunJiao Yang
 */
public class MenuSpecification {

  /**
   * 匹配根菜单（无父菜单）。
   *
   * @return 查询条件
   */
  public static Specification<MenuEntity> allRoot() {
    return (root, query, cb) -> cb.isNull(root.get("parent"));
  }

  /**
   * 按菜单主键精确匹配。
   *
   * @param id 菜单主键
   * @return 查询条件
   */
  public static Specification<MenuEntity> idEqual(String id) {
    return (root, query, cb) -> StringUtils.isBlank(id) ? null : cb.equal(root.get("id"), id);
  }

  /**
   * 按父菜单主键精确匹配。
   *
   * @param parentId 父菜单主键
   * @return 查询条件
   */
  public static Specification<MenuEntity> parentIdEqual(String parentId) {
    return (root, query, cb) ->
        StringUtils.isBlank(parentId) ? null : cb.equal(root.get("parentId"), parentId);
  }

  /**
   * 按启用状态精确匹配菜单。
   *
   * @param enabled 启用状态
   * @return 查询条件
   */
  public static Specification<MenuEntity> enabledEqual(YesNoEnum enabled) {
    return (root, query, cb) -> enabled == null ? null : cb.equal(root.get("enabled"), enabled);
  }

  /**
   * 按菜单名称精确匹配。
   *
   * @param name 菜单名称
   * @return 查询条件
   */
  public static Specification<MenuEntity> nameEqual(String name) {
    return (root, query, cb) -> StringUtils.isBlank(name) ? null : cb.equal(root.get("name"), name);
  }

  /**
   * 按菜单名称模糊匹配。
   *
   * @param name 菜单名称
   * @return 查询条件
   */
  public static Specification<MenuEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 按菜单路径精确匹配。
   *
   * @param path 菜单路径
   * @return 查询条件
   */
  public static Specification<MenuEntity> pathEqual(String path) {
    return (root, query, cb) -> StringUtils.isBlank(path) ? null : cb.equal(root.get("path"), path);
  }

  /**
   * 按菜单路径模糊匹配。
   *
   * @param path 菜单路径
   * @return 查询条件
   */
  public static Specification<MenuEntity> pathLike(String path) {
    return (root, query, cb) ->
        StringUtils.isBlank(path) ? null : cb.like(root.get("path"), like(path));
  }

  /**
   * 按菜单标题模糊匹配。
   *
   * @param title 菜单标题
   * @return 查询条件
   */
  public static Specification<MenuEntity> titleLike(String title) {
    return (root, query, cb) ->
        StringUtils.isBlank(title) ? null : cb.like(root.get("title"), like(title));
  }

  /**
   * 匹配菜单类型属于指定集合的菜单。
   *
   * @param menuTypes 菜单类型集合
   * @return 查询条件
   */
  public static Specification<MenuEntity> typeIn(Collection<MenuType> menuTypes) {
    return (root, query, cb) -> menuTypes == null ? null : root.get("type").in(menuTypes);
  }

  /**
   * 匹配菜单类型不属于指定集合的菜单。
   *
   * @param menuTypes 菜单类型集合
   * @return 查询条件
   */
  public static Specification<MenuEntity> typeNotIn(Collection<MenuType> menuTypes) {
    return Specification.not(typeIn(menuTypes));
  }
}
