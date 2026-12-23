package tutorials4j.feature.core.event.local;

import lombok.Data;
import tutorials4j.feature.core.model.AuthStatus;

/**
 * 本地认证事件，携带认证用户、客户端环境及认证结果信息。
 *
 * @author YunJiao Yang
 */
@Data
public class AuthEvent {
  /** 用户标识 */
  private String userId;

  /** 用户名 */
  private String username;

  /** 姓名 */
  private String name;

  /** 手机号 */
  private String phoneNumber;

  /** 邮箱 */
  private String email;

  /** IP 地址 */
  private String ipAddress;

  /** 地区 */
  private String region;

  /** 平台 */
  private String platform;

  /** 浏览器 */
  private String browser;

  /** 认证状态 */
  private AuthStatus status;
}
