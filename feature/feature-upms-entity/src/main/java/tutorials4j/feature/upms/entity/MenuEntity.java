package tutorials4j.feature.upms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 菜单实体，对应表 upms_menu，保存前端路由、菜单展示属性及角色关联，支持通过父级形成树形结构，并在持久化时维护完整标题。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Entity
@Table(
    name = "upms_menu",
    indexes = {@Index(name = "upms_menu_idx1", columnList = "parent_id")})
public class MenuEntity extends UpmsEntity {
  /** 父级菜单标识 */
  @Column(name = "parent_id", insertable = false, updatable = false)
  private String parentId;

  /** 父级菜单 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "upms_menu_fk1"))
  private MenuEntity parent;

  /** 路由路径 */
  @Column private String path;

  /** 路由名称 */
  @Column private String name;

  /** 路由组件 */
  @Column private String component;

  /** 重定向地址 */
  @Column private String redirect;

  /** 类型：link-链接，embedded-内嵌，catalog-目录， button-按钮， menu-菜单 */
  @Column
  @Enumerated(EnumType.STRING)
  private MenuType type;

  /** 激活图标（菜单）; 用于配置页面的激活图标，会在菜单中显示。一般会配合图标库使用，如果是http链接，会自动加载图片 */
  @Column private String activeIcon;

  /** 当前激活的菜单，有时候不想激活现有菜单，需要激活父级菜单时使用; 用于配置当前激活的菜单，有时候页面没有显示在菜单内，需要激活父级菜单时使用。 */
  @Column private String activePath;

  /** 是否固定标签页;用 于配置页面是否固定标签页，固定后页面不可关闭。 默认 false */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum affixTab;

  /** 固定标签页的顺序; 用于配置页面固定标签页的排序, 采用升序排序。 默认 0 */
  @Column private Integer affixTabOrder;

  /** 需要特定的角色标识才可以访问; 用于配置页面的权限，只有拥有对应权限的用户才能访问页面，不配置则不需要权限。 默认 [] */
  @Column private String authority;

  /** 徽标; 用于配置页面的徽标，会在菜单显示。 */
  @Column private String badge;

  /** 徽标类型: 'dot' | 'normal'; 用于配置页面的徽标类型，dot 为小红点，normal 为文本。 */
  @Column private String badgeType;

  /** 徽标颜色: 'default' | 'destructive' | 'primary' | 'success' | 'warning'; 用于配置页面的徽标颜色。 */
  @Column private String badgeVariants;

  /** 当前路由的子级在菜单中不展现; 用于配置页面的子页面是否在菜单中隐藏，隐藏后子页面不会在菜单中显示。 默认 false */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum hideChildrenInMenu;

  /** 当前路由在面包屑中不展现; 用于配置页面是否在面包屑中隐藏，隐藏后页面不会在面包屑中显示。 默认 false */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum hideInBreadcrumb;

  /** 当前路由在菜单中不展现; 用于配置页面是否在菜单中隐藏，隐藏后页面不会在菜单中显示。 默认 false */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum hideInMenu;

  /** 当前路由在标签页不展现; 用于配置页面是否在标签页中隐藏，隐藏后页面不会在标签页中显示。 默认 false */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum hideInTab;

  /** 图标（菜单/tab）; 用于配置页面的图标，会在菜单和标签页中显示。一般会配合图标库使用，如果是http链接，会自动加载图片。 */
  @Column private String icon;

  /** iframe 地址; 用于配置内嵌页面的 iframe 地址，设置后会在当前页面内嵌对应的页面。 */
  @Column private String iframeSrc;

  /** 开启KeepAlive缓存，默认false; 用于配置页面是否开启缓存，开启后页面会缓存，不会重新加载，仅在标签页启用时有效。 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum keepAlive;

  /** 外链-跳转路径; 用于配置外链跳转路径，会在新窗口打开。 */
  @Column private String link;

  /** 标签页最大打开数量; 用于配置标签页最大打开数量，设置后会在打开新标签页时自动关闭最早打开的标签页(仅在打开同名标签页时生效)。 默认 false */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum maxNumOfOpenTab;

  /**
   * 当前路由不使用基础布局（仅在顶级生效）;
   * 用于配置当前路由不使用基础布局，仅在顶级时生效。默认情况下，所有的路由都会被包裹在基础布局中（包含顶部以及侧边等导航部件），如果你的页面不需要这些部件，可以设置 noBasicLayout
   * 为 true。
   */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum noBasicLayout;

  /** 在新窗口打开; 设置为 true 时，会在新窗口打开页面。 */
  @Column
  @Enumerated(EnumType.STRING)
  private YesNoEnum openInNewWindow;

  /** 用于路由->菜单排序; 用于配置页面的排序，用于路由到菜单排序。 注意: 排序仅针对一级菜单有效，二级菜单的排序需要在对应的一级菜单中按代码顺序设置。 */
  @Column private Integer order;

  /** 菜单所携带的参数; 用于配置页面的菜单参数，会在菜单中传递给页面。 */
  @Column private String query;

  /** 标题名称 */
  @Column private String title;

  /** 完整标题，由父级完整标题与当前标题拼接而成 */
  @Column private String fullTitle;

  /** 子级菜单列表，按路由路径升序 */
  @OneToMany(mappedBy = "parent")
  @OrderBy("path ASC")
  private List<MenuEntity> children = new ArrayList<>();

  /** 关联角色集合 */
  @ManyToMany(mappedBy = "menus")
  private Set<RoleEntity> roles = new HashSet<>();

  /** 持久化前回调，填充默认启用状态并更新完整标题。 */
  @Override
  protected void prePersist() {
    super.prePersist();
    setFullTitleDefault();
  }

  /** 更新前回调，更新完整标题。 */
  @Override
  protected void preUpdate() {
    super.preUpdate();
    setFullTitleDefault();
  }

  /** 根据父级完整标题与当前标题计算并设置当前菜单的完整标题。 */
  protected void setFullTitleDefault() {
    if (parent != null) {
      fullTitle = parent.getFullTitle() + "/" + title;
    } else {
      fullTitle = title;
    }
  }
}
