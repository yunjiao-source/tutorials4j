package tutorials4j.feature.core.properties;

import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * UPMS 功能模块配置属性，绑定前缀为 {@code PropertyConsts.PROPERTY_FEATURE_UPMS} 的配置项。
 *
 * @author YunJiao Yang
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_FEATURE_UPMS)
public class UpmsFeatureProperties {
  /** 用户账号默认有效期，创建用户时用于计算账号过期时间 */
  private Duration accountExpire = Duration.ofDays(90);

  /** 用户凭证默认有效期，创建用户时用于计算凭证过期时间 */
  private Duration credentialsExpire = Duration.ofDays(90);

  /** 登录失败次数上限 */
  private Integer maxLoginFailCount = 5;

  /** 认证历史清理配置 */
  private ClearAuthHistoryOptions clearAuthHistory = new ClearAuthHistoryOptions();

  /** 认证历史清理配置。 */
  @Data
  public static class ClearAuthHistoryOptions {
    /** 认证历史数据保留时长，超过该时长的数据会被清理 */
    private Duration dataExpired = Duration.ofDays(90);

    /** 单次清理任务的最大循环次数 */
    private int maxLoopCount = 10;

    /** 每轮清理的最大数据条数 */
    private int maxSizePreLoop = 999;
  }
}
