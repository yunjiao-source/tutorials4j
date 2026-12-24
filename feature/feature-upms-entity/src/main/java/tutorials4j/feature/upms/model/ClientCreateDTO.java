package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 客户端创建参数，在客户端更新参数的基础上增加客户端标识与客户端秘钥。
 *
 * @author YunJiao Yang
 */
@Schema(description = "客户端创建参数，继承客户端更新参数的全部字段，并增加客户端标识与客户端秘钥；名称与授权配置继承自 ClientUpdateDTO 且必填。")
@Getter
@Setter
public class ClientCreateDTO extends ClientUpdateDTO {
  /** 客户端标识 */
  @Schema(description = "客户端标识，全局唯一", example = "demo-client")
  private String clientId;

  /** 客户端秘钥 */
  @Schema(
      description = "客户端秘钥；为空时会在持久化前自动生成 UUID",
      example = "9f1c2d3e-4a5b-6c7d-8e9f-0a1b2c3d4e5f")
  private String clientSecret;
}
