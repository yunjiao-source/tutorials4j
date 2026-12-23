package tutorials4j.feature.upms;

import java.util.function.Consumer;
import tutorials4j.feature.upms.entity.ClientEntity;

/**
 * UPMS 功能模块的扩展点管理器，以单例方式向外部提供客户端默认值填充等扩展回调的注册入口。
 *
 * @author YunJiao Yang
 */
public final class UpmsFeatureManager {
  /** 禁止外部实例化，请通过 {@link #getInstance()} 获取单例 */
  private UpmsFeatureManager() {}

  /** 基于静态内部类的延迟初始化单例持有者 */
  private static class Holder {
    private static final UpmsFeatureManager INSTANCE = new UpmsFeatureManager();
  }

  /**
   * 获取 {@link UpmsFeatureManager} 单例。
   *
   * @return 管理器单例
   */
  public static UpmsFeatureManager getInstance() {
    return UpmsFeatureManager.Holder.INSTANCE;
  }

  /** 客户端实体创建或更新时的默认值填充回调，默认不做任何处理 */
  public Consumer<ClientEntity> setClientEntityDefaultValue = (clientEntity) -> {};
}
