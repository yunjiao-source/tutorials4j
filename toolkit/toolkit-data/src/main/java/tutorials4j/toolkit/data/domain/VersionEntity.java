package tutorials4j.toolkit.data.domain;

/**
 * 带版本号的实体接口，用于乐观锁控制。
 *
 * @author YunJiao Yang
 */
public interface VersionEntity extends Entity {
  /**
   * 获取版本号。
   *
   * @return 版本号
   */
  Integer getVersion();

  /**
   * 设置版本号。
   *
   * @param version 版本号
   */
  void setVersion(Integer version);
}
