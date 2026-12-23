package tutorials4j.feature.upms.model;

import java.util.Map;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import tutorials4j.feature.upms.exception.UpmsFeatureErrorCode;

/**
 * UnionID 创建参数，包含用户、主体、标识前缀、UnionID 及附属属性。
 *
 * @author YunJiao Yang
 */
@Data
@Builder
public class OidcUserUnionIdCreateDTO {
  /** 用户标识 */
  private String userId;

  /** 主体标识 */
  private String subjectId;

  /** 标识前缀 */
  private String prefix;

  /** UnionID */
  private String unionId;

  /** 附属属性映射 */
  private Map<String, String> attrMap;

  /**
   * 校验创建 UnionID 所需的字段是否齐全。
   *
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当用户标识、主体标识、前缀或 UnionID 为空白时抛出
   */
  public void validate() {
    if (StringUtils.isAnyBlank(userId, subjectId, prefix, unionId)) {
      throw UpmsFeatureErrorCode.UNION_ID_CREATE_FAIL
          .throwed()
          .param("userId", userId)
          .param("subjectId", subjectId)
          .param("prefix", prefix)
          .param("unionId", unionId);
    }
  }
}
