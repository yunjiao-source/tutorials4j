package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(
    description =
        "客户端更新参数，包含客户端名称、授权范围、回调地址、grant_type、Token 时长与数量配置及刷新、自动确认开关；clientName、contractScopes、allowRedirectUris、allowGrantTypes 必填。")
@Getter
@Setter
public class ClientUpdateDTO {

  /** 客户端名称 */
  @Schema(description = "客户端名称，必填", example = "示例客户端", requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "名称是必须的")
  private String clientName;

  /** 应用签约的所有权限 */
  @Schema(
      description = "应用签约的所有权限，必填",
      example = "[\"openid\",\"profile\"]",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty(message = "应用签约的所有权限是必须的")
  private List<String> contractScopes;

  /** 应用允许授权的所有 URL（可使用通配符） */
  @Schema(
      description = "应用允许授权的所有 URL，可使用 * 号通配符，必填",
      example = "[\"https://example.com/callback\"]",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty(message = "应用允许授权的所有URL是必须的")
  private List<String> allowRedirectUris;

  /** 应用允许的所有 grant_type */
  @Schema(
      description = "应用允许的所有 grant_type，必填",
      example = "[\"authorization_code\",\"refresh_token\"]",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotEmpty(message = "应用允许的所有类型（grant_type）是必须的")
  private List<String> allowGrantTypes;

  /** 应用主体标识 */
  @Schema(description = "应用主体标识", example = "1850000000000000000")
  private String subjectId;

  /** Access-Token 有效时长（秒） */
  @Schema(description = "Access-Token 有效时长（秒）", example = "3600")
  private Long accessTokenTimeout;

  /** Refresh-Token 有效时长（秒） */
  @Schema(description = "Refresh-Token 有效时长（秒）", example = "2592000")
  private Long refreshTokenTimeout;

  /** Client-Token 有效时长（秒） */
  @Schema(description = "Client-Token 有效时长（秒）", example = "7200")
  private Long clientTokenTimeout;

  /** 单个用户最多同时存在的 Access-Token 数量 */
  @Schema(description = "单个用户最多同时存在的 Access-Token 数量", example = "12")
  private Integer maxAccessTokenCount;

  /** 单个用户最多同时存在的 Refresh-Token 数量 */
  @Schema(description = "单个用户最多同时存在的 Refresh-Token 数量", example = "12")
  private Integer maxRefreshTokenCount;

  /** 最多同时存在的 Client-Token 数量 */
  @Schema(description = "最多同时存在的 Client-Token 数量", example = "12")
  private Integer maxClientTokenCount;

  /** 是否在刷新 Access-Token 时生成新的 Refresh-Token */
  @Schema(description = "是否在刷新 Access-Token 时生成新的 Refresh-Token", example = "yes")
  private YesNoEnum isNewRefresh;

  /** 是否允许自动确认授权 */
  @Schema(description = "是否允许自动确认授权；高危配置，禁止向不被信任的第三方开启此选项", example = "no")
  private YesNoEnum isAutoConfirm;
}
