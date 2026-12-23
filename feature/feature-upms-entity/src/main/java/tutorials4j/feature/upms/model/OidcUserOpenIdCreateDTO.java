package tutorials4j.feature.upms.model;

import java.util.Map;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import tutorials4j.feature.upms.exception.UpmsFeatureErrorCode;

/**
 * OpenID 创建参数，包含用户、客户端、标识前缀、OpenID 及附属属性。
 *
 * @author YunJiao Yang
 */
@Data
@Builder
public class OidcUserOpenIdCreateDTO {
  /** 用户标识 */
  private String userId;

  /** 客户端标识 */
  private String clientId;

  /** 标识前缀 */
  private String prefix;

  /** OpenID */
  private String openId;

  /** 附属属性映射 */
  private Map<String, String> attrMap;

  /**
   * 校验创建 OpenID 所需的字段是否齐全。
   *
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当用户标识、客户端标识、前缀或 OpenID 为空白时抛出
   */
  public void validate() {
    if (StringUtils.isAnyBlank(userId, clientId, prefix, openId)) {
      throw UpmsFeatureErrorCode.OPEN_ID_CREATE_FAIL
          .throwed()
          .param("userId", userId)
          .param("clientId", clientId)
          .param("prefix", prefix)
          .param("openId", openId);
    }
  }
}
