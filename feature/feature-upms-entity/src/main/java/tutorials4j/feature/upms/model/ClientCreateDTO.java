package tutorials4j.feature.upms.model;

import lombok.Getter;
import lombok.Setter;

/**
 * 客户端创建参数，在客户端更新参数的基础上增加客户端标识与客户端秘钥。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class ClientCreateDTO extends ClientUpdateDTO {
  /** 客户端标识 */
  private String clientId;

  /** 客户端秘钥 */
  private String clientSecret;
}
