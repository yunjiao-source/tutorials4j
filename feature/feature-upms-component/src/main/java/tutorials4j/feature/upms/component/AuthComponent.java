package tutorials4j.feature.upms.component;

import java.time.Instant;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.exception.UpmsFeatureErrorCode;
import tutorials4j.toolkit.core.model.UserModel;
import tutorials4j.toolkit.core.model.UserStatus;

/**
 * 认证组件，校验用户账户状态、账号与凭证有效期、登录失败次数以及密码，供登录流程调用。
 *
 * @author Yun Jiao
 */
@Component
@RequiredArgsConstructor
public class AuthComponent {
  private final PasswordEncoder passwordEncoder;
  private final LoginCounterComponent loginCounterComponent;

  /**
   * 校验用户认证信息，依次检查账户状态、账号有效期、凭证有效期、登录失败次数和密码，密码不匹配时累计失败次数。
   *
   * @param userModel 用户模型
   * @param password 待校验的明文密码
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 账户非活动、账号或凭证已过期、登录失败次数过多或密码错误时抛出
   */
  public void authenticate(UserModel userModel, String password) {
    Assert.hasText("userModel", "userModel must not be null or empty");
    Assert.hasText("password", "password must not be null or empty");

    if (!Objects.equals(UserStatus.active, userModel.getStatus())) {
      throw UpmsFeatureErrorCode.AUTH_FAIL.throwed("账户非活动状态");
    }

    Instant now = Instant.now();
    if (userModel.getAccountExpireAt() != null
        && userModel.getAccountExpireAt().getEpochSecond() < now.getEpochSecond()) {
      throw UpmsFeatureErrorCode.AUTH_FAIL.throwed("账户已过期");
    }
    if (userModel.getCredentialsExpireAt() != null
        && userModel.getCredentialsExpireAt().getEpochSecond() < now.getEpochSecond()) {
      throw UpmsFeatureErrorCode.AUTH_FAIL.throwed("密码已过期");
    }

    if (loginCounterComponent.check(userModel.getUsername())) {
      // 超过失败次数
      throw UpmsFeatureErrorCode.TOO_MANY_LOGIN_FAIL.throwed();
    }

    if (!passwordEncoder.matches(password, userModel.getPassword())) {
      loginCounterComponent.counting(userModel.getUsername());
      throw UpmsFeatureErrorCode.AUTH_FAIL.throwed("用户名或密码错误");
    }
  }
}
