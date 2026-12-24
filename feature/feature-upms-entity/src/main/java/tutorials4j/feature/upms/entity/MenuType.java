package tutorials4j.feature.upms.entity;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 菜单类型，标识菜单、目录、按钮及链接等不同菜单节点。
 *
 * @author Yun Jiao
 */
@Schema(description = "菜单类型：link-外链、embedded-内嵌页面、catalog-目录、button-按钮、menu-菜单")
public enum MenuType {
  /** 外链 */
  @Schema(description = "外链")
  link,
  /** 内嵌页面 */
  @Schema(description = "内嵌页面")
  embedded,
  /** 目录 */
  @Schema(description = "目录")
  catalog,
  /** 按钮 */
  @Schema(description = "按钮")
  button,
  /** 菜单 */
  @Schema(description = "菜单")
  menu
}
