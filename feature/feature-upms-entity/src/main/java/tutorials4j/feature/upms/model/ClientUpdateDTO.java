package tutorials4j.feature.upms.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 客户端更新参数，包含客户端名称、授权范围、回调地址、Token 配置及自动确认等设置。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class ClientUpdateDTO {

  /** 客户端名称 */
  @NotBlank(message = "名称是必须的")
  private String clientName;

  /** 应用签约的所有权限 */
  @NotEmpty(message = "应用签约的所有权限是必须的")
  private List<String> contractScopes;

  /** 应用允许授权的所有 URL（可使用通配符） */
  @NotEmpty(message = "应用允许授权的所有URL是必须的")
  private List<String> allowRedirectUris;

  /** 应用允许的所有 grant_type */
  @NotEmpty(message = "应用允许的所有类型（grant_type）是必须的")
  private List<String> allowGrantTypes;

  /** 应用主体标识 */
  private String subjectId;

  /** Access-Token 有效时长（秒） */
  private Long accessTokenTimeout;

  /** Refresh-Token 有效时长（秒） */
  private Long refreshTokenTimeout;

  /** Client-Token 有效时长（秒） */
  private Long clientTokenTimeout;

  /** 单个用户最多同时存在的 Access-Token 数量 */
  private Integer maxAccessTokenCount;

  /** 单个用户最多同时存在的 Refresh-Token 数量 */
  private Integer maxRefreshTokenCount;

  /** 最多同时存在的 Client-Token 数量 */
  private Integer maxClientTokenCount;

  /** 是否在刷新 Access-Token 时生成新的 Refresh-Token */
  private YesNoEnum isNewRefresh;

  /** 是否允许自动确认授权 */
  private YesNoEnum isAutoConfirm;
}
