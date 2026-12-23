package tutorials4j.feature.upms.entity;

/**
 * 菜单类型，标识菜单、目录、按钮及链接等不同菜单节点。
 *
 * @author Yun Jiao
 */
public enum MenuType {
  /** 外链 */
  link,
  /** 内嵌页面 */
  embedded,
  /** 目录 */
  catalog,
  /** 按钮 */
  button,
  /** 菜单 */
  menu
}
