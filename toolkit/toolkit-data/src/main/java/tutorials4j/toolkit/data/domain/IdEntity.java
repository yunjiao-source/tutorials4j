package tutorials4j.toolkit.data.domain;

import java.io.Serializable;

/**
 * 带主键的实体接口，统一实体的主键访问方式。
 *
 * <p>主键类型由泛型参数 {@code ID} 指定，默认以主键是否为 {@code null} 判断实体是否为新建。
 *
 * @param <ID> 主键类型，必须可序列化
 * @author YunJiao Yang
 */
public interface IdEntity<ID extends Serializable> extends Entity {
  /**
   * 获取实体主键。
   *
   * @return 主键，新建实体可能为 {@code null}
   */
  ID getId();

  /**
   * 设置实体主键。
   *
   * @param pk 主键
   */
  void setId(ID pk);

  /**
   * 判断实体是否为新建。
   *
   * @return 主键为 {@code null} 时返回 {@code true}，否则返回 {@code false}
   */
  default boolean isNew() {
    return getId() == null;
  }
}
