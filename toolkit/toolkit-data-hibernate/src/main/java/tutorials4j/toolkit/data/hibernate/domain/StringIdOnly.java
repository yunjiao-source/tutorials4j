package tutorials4j.toolkit.data.hibernate.domain;

/**
 * 仅包含字符串主键的投影接口，可用于只查询主键字段的投影查询。
 *
 * @author Yun Jiao
 */
public interface StringIdOnly {
  /**
   * 获取字符串形式的主键。
   *
   * @return 主键
   */
  String getId();
}
