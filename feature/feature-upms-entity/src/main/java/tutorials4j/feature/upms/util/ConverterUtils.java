package tutorials4j.feature.upms.util;

import java.util.function.Function;
import org.springframework.beans.BeanUtils;
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.toolkit.core.model.UserModel;

/**
 * UPMS 模型转换工具，以单例方式提供实体到领域模型的转换函数。
 *
 * @author YunJiao Yang
 */
public class ConverterUtils {
  /** 禁止外部实例化，请通过 {@link #getInstance()} 获取单例 */
  private ConverterUtils() {}

  /** 基于静态内部类的延迟初始化单例持有者 */
  private static class Holder {
    private static final ConverterUtils INSTANCE = new ConverterUtils();
  }

  /**
   * 获取 {@link ConverterUtils} 单例。
   *
   * @return 转换工具单例
   */
  public static ConverterUtils getInstance() {
    return Holder.INSTANCE;
  }

  /** 将用户实体转换为用户模型的转换函数 */
  public Function<UserEntity, UserModel> convertUserEntity =
      (userEntity) -> {
        UserModel userModel = new UserModel();
        BeanUtils.copyProperties(userEntity, userModel);
        userModel.setUserId(userEntity.getId());

        return userModel;
      };
}
