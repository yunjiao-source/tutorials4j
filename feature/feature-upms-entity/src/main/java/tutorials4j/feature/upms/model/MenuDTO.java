package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 菜单创建或更新参数，包含菜单路径、组件、显示属性及路由元信息。
 *
 * @author Yun Jiao
 */
@Data
public class MenuDTO {
  /** 父级菜单标识 */
  private String parentId;

  /** 路由路径 */
  @NotBlank(message = "路径是必须的")
  private String path;

  /** 路由名称 */
  @NotBlank(message = "名称是必须的")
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
}
