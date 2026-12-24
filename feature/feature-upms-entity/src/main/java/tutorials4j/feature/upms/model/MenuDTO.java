package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 菜单创建或更新参数，包含菜单路径、组件、显示属性及路由元信息。
 *
 * @author Yun Jiao
 */
@Schema(description = "菜单创建或更新参数，包含父级菜单、路由路径、组件、显示属性、标签页配置及路由元信息；path 与 name 必填。")
@Data
public class MenuDTO {
  /** 父级菜单标识 */
  @Schema(description = "父级菜单标识；创建时非空则关联该父菜单，空白时创建根菜单", example = "1850000000000000000")
  private String parentId;

  /** 路由路径 */
  @Schema(
      description = "路由路径，必填",
      example = "/system/menu",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "路径是必须的")
  private String path;

  /** 路由名称 */
  @Schema(
      description = "路由名称，必填",
      example = "SystemMenu",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 路由组件 */
  @Schema(description = "路由组件", example = "/system/menu/index")
  private String component;

  /** 重定向地址 */
  @Schema(description = "重定向地址", example = "/system/menu/list")
  private String redirect;

  /** 菜单类型 */
  @Schema(description = "菜单类型：link-外链、embedded-内嵌页面、catalog-目录、button-按钮、menu-菜单", example = "menu")
  private MenuType type;

  /** 激活图标 */
  @Schema(description = "激活图标；菜单激活时显示的图标，可配置图标库图标或 http 图片地址", example = "carbon:home")
  private String activeIcon;

  /** 当前激活菜单路径 */
  @Schema(description = "当前激活菜单路径；页面未显示在菜单中时，可指定需要激活的父级菜单路径", example = "/system/menu")
  private String activePath;

  /** 是否固定标签页 */
  @Schema(description = "是否固定标签页；固定后页面标签不可关闭", example = "yes")
  private YesNoEnum affixTab;

  /** 固定标签页排序值 */
  @Schema(description = "固定标签页排序值，采用升序排序", example = "1")
  private Integer affixTabOrder;

  /** 访问所需权限标识 */
  @Schema(description = "访问所需权限标识；不配置时不需要权限", example = "Upms:Menu:List")
  private String authority;

  /** 徽标内容 */
  @Schema(description = "徽标内容；会在菜单中显示", example = "new")
  private String badge;

  /** 徽标类型 */
  @Schema(description = "徽标类型：dot-小红点、normal-文本", example = "normal")
  private String badgeType;

  /** 徽标颜色 */
  @Schema(description = "徽标颜色：default、destructive、primary、success、warning", example = "primary")
  private String badgeVariants;

  /** 子级是否在菜单中隐藏 */
  @Schema(description = "子级是否在菜单中隐藏；隐藏后子页面不在菜单中显示", example = "no")
  private YesNoEnum hideChildrenInMenu;

  /** 是否在面包屑中隐藏 */
  @Schema(description = "是否在面包屑中隐藏；隐藏后页面不在面包屑中显示", example = "no")
  private YesNoEnum hideInBreadcrumb;

  /** 是否在菜单中隐藏 */
  @Schema(description = "是否在菜单中隐藏；隐藏后页面不在菜单中显示", example = "no")
  private YesNoEnum hideInMenu;

  /** 是否在标签页中隐藏 */
  @Schema(description = "是否在标签页中隐藏；隐藏后页面不在标签页中显示", example = "no")
  private YesNoEnum hideInTab;

  /** 图标 */
  @Schema(description = "图标；在菜单和标签页中显示，可配置图标库图标或 http 图片地址", example = "carbon:menu")
  private String icon;

  /** 内嵌页面地址 */
  @Schema(description = "内嵌页面地址；设置后会在当前页面内嵌对应页面", example = "https://example.com/embed")
  private String iframeSrc;

  /** 是否开启页面缓存 */
  @Schema(description = "是否开启页面缓存；仅在标签页启用时有效", example = "no")
  private YesNoEnum keepAlive;

  /** 外链跳转路径 */
  @Schema(description = "外链跳转路径", example = "https://example.com")
  private String link;

  /** 标签页最大打开数量 */
  @Schema(description = "标签页最大打开数量；打开新标签页时自动关闭最早打开的标签页", example = "5")
  private Integer maxNumOfOpenTab;

  /** 是否不使用基础布局 */
  @Schema(description = "是否不使用基础布局；仅在顶级路由生效", example = "no")
  private YesNoEnum noBasicLayout;

  /** 是否在新窗口打开 */
  @Schema(description = "是否在新窗口打开页面", example = "no")
  private YesNoEnum openInNewWindow;

  /** 排序值 */
  @Schema(description = "排序值；用于路由到菜单排序", example = "1")
  private Integer order;

  /** 菜单携带参数 */
  @Schema(description = "菜单携带参数；会传递给页面", example = "id=1")
  private String query;

  /** 标题名称 */
  @Schema(description = "标题名称", example = "菜单管理")
  private String title;
}
