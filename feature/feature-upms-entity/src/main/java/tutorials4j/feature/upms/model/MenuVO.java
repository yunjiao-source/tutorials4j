package tutorials4j.feature.upms.model;

import cn.hutool.core.lang.Opt;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 菜单视图对象，用于返回菜单信息，并支持由实体转换及构建为带路由元信息的树形结构。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
public class MenuVO extends UpmsVO {
  /** 父级菜单标识 */
  private String parentId;

  /** 路由路径 */
  private String path;

  /** 路由名称 */
  private String name;

  /** 路由组件 */
  private String component;

  /** 重定向地址 */
  private String redirect;

  /** 菜单类型 */
  private MenuType type;

  /** 激活图标 */
  private String activeIcon;

  /** 当前激活菜单路径 */
  private String activePath;

  /** 是否固定标签页 */
  private YesNoEnum affixTab;

  /** 固定标签页排序值 */
  private Integer affixTabOrder;

  /** 访问所需权限标识 */
  private String authority;

  /** 徽标内容 */
  private String badge;

  /** 徽标类型 */
  private String badgeType;

  /** 徽标颜色 */
  private String badgeVariants;

  /** 子级是否在菜单中隐藏 */
  private YesNoEnum hideChildrenInMenu;

  /** 是否在面包屑中隐藏 */
  private YesNoEnum hideInBreadcrumb;

  /** 是否在菜单中隐藏 */
  private YesNoEnum hideInMenu;

  /** 是否在标签页中隐藏 */
  private YesNoEnum hideInTab;

  /** 图标 */
  private String icon;

  /** 内嵌页面地址 */
  private String iframeSrc;

  /** 是否开启页面缓存 */
  private YesNoEnum keepAlive;

  /** 外链跳转路径 */
  private String link;

  /** 标签页最大打开数量 */
  private Integer maxNumOfOpenTab;

  /** 是否不使用基础布局 */
  private YesNoEnum noBasicLayout;

  /** 是否在新窗口打开 */
  private YesNoEnum openInNewWindow;

  /** 排序值 */
  private Integer order;

  /** 菜单携带参数 */
  private String query;

  /** 标题名称 */
  private String title;

  /** 完整标题，由父级完整标题与当前标题拼接而成 */
  private String fullTitle;

  /** 启用状态 */
  private YesNoEnum enabled;

  /** 数据保留标记 */
  private YesNoEnum reserved;

  /**
   * 将菜单实体转换为菜单视图对象。
   *
   * @param entity 菜单实体
   * @return 菜单视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static MenuVO of(MenuEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    MenuVO vo = new MenuVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将菜单实体集合转换为菜单视图对象列表。
   *
   * @param entities 菜单实体集合
   * @return 菜单视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<MenuVO> of(Collection<MenuEntity> entities) {
    Assert.notNull(entities, "entity must not be null");

    return entities.stream().map(MenuVO::of).toList();
  }

  /**
   * 将菜单视图列表构建为树形结构，并填充路由与元信息。
   *
   * @param menus 菜单视图列表
   * @param rootId 根节点标识
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code menus} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<MenuVO> menus, String rootId) {
    Assert.notNull(menus, "menus must not be null");

    return TreeUtil.build(
        menus,
        rootId,
        (menu, tree) -> {
          tree.setId(menu.getId());
          tree.setParentId(menu.getParentId());
          tree.setName(menu.getName());
          if (menu.getOrder() != null) {
            tree.setWeight(menu.getOrder());
          }

          tree.putExtra("pid", menu.getParentId());
          tree.putExtra("path", menu.getPath());
          tree.putExtra("name", menu.getName());
          tree.putExtra("fullTitle", menu.getFullTitle());
          tree.putExtra("component", menu.getComponent());
          tree.putExtra("redirect", menu.getRedirect());
          tree.putExtra("type", menu.getType());
          tree.putExtra("reserved", menu.getReserved());
          tree.putExtra("enabled", menu.getEnabled());

          Map<String, Object> metaMap = new HashMap<>();
          Opt.ofBlankAble(menu.getActiveIcon())
              .ifPresent(value -> metaMap.put("activeIcon", value));
          Opt.ofBlankAble(menu.getActivePath())
              .ifPresent(value -> metaMap.put("activePath", value));
          Opt.ofNullable(menu.getAffixTab()).ifPresent(value -> metaMap.put("affixTab", value));
          Opt.ofNullable(menu.getAffixTabOrder())
              .ifPresent(value -> metaMap.put("affixTabOrder", value));
          Opt.ofBlankAble(menu.getAuthority())
              .ifPresent(value -> metaMap.put("authority", value.split(",")));
          Opt.ofBlankAble(menu.getBadge()).ifPresent(value -> metaMap.put("badge", value));
          Opt.ofBlankAble(menu.getBadgeType()).ifPresent(value -> metaMap.put("badgeType", value));
          Opt.ofBlankAble(menu.getBadgeVariants())
              .ifPresent(value -> metaMap.put("badgeVariants", value));
          Opt.ofNullable(menu.getHideChildrenInMenu())
              .ifPresent(value -> metaMap.put("hideChildrenInMenu", value));
          Opt.ofNullable(menu.getHideInBreadcrumb())
              .ifPresent(value -> metaMap.put("hideInBreadcrumb", value));
          Opt.ofNullable(menu.getHideInMenu()).ifPresent(value -> metaMap.put("hideInMenu", value));
          Opt.ofNullable(menu.getHideInTab()).ifPresent(value -> metaMap.put("hideInTab", value));
          Opt.ofBlankAble(menu.getIcon()).ifPresent(value -> metaMap.put("icon", value));
          Opt.ofBlankAble(menu.getIframeSrc()).ifPresent(value -> metaMap.put("iframeSrc", value));
          Opt.ofNullable(menu.getKeepAlive()).ifPresent(value -> metaMap.put("keepAlive", value));
          Opt.ofBlankAble(menu.getLink()).ifPresent(value -> metaMap.put("link", value));
          Opt.ofNullable(menu.getMaxNumOfOpenTab())
              .ifPresent(value -> metaMap.put("maxNumOfOpenTab", value));
          Opt.ofNullable(menu.getNoBasicLayout())
              .ifPresent(value -> metaMap.put("noBasicLayout", value));
          Opt.ofNullable(menu.getOpenInNewWindow())
              .ifPresent(value -> metaMap.put("openInNewWindow", value));
          Opt.ofNullable(menu.getOrder()).ifPresent(value -> metaMap.put("order", value));
          Opt.ofBlankAble(menu.getQuery()).ifPresent(value -> metaMap.put("query", value));
          Opt.ofBlankAble(menu.getTitle()).ifPresent(value -> metaMap.put("title", value));

          tree.putExtra("meta", metaMap);
        });
  }

  /**
   * 将菜单视图列表构建为树形结构，根节点标识为 {@code null}。
   *
   * @param menus 菜单视图列表
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code menus} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<MenuVO> menus) {
    return toTree(menus, null);
  }
}
