package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * OAuth2 客户端实体，对应表 upms_client，保存应用的秘钥、授权范围、回调地址及 Token 配置等。
 *
 * @author YunJiao Yang
 */
@Schema(description = "OAuth2 客户端实体，对应表 upms_client，保存应用的秘钥、授权范围、回调地址及 Token 配置等；持久化前为缺省字段填充默认值。")
@Getter
@Setter
public class ClientVO extends UpmsVO {
  /** 应用id，应该全局唯一 */
  @Schema(description = "应用 ID，全局唯一（数据库唯一约束）", example = "demo-client")
  private String clientId;

  /** 应用秘钥 */
  @Schema(description = "应用秘钥；为空时在持久化前自动生成 UUID", example = "aaaa-bbbb-cccc-dddd-eeee")
  private String clientSecret;

  /** 应用名称 */
  @Schema(description = "应用名称", example = "示例客户端")
  private String clientName;

  /** 应用签约的所有权限 */
  @Schema(description = "应用签约的所有权限", example = "[\"openid\",\"profile\"]")
  private List<String> contractScopes;

  /** 应用允许授权的所有URL（可以使用 * 号通配符） */
  @Schema(
      description = "应用允许授权的所有 URL（可以使用 * 号通配符）",
      example = "[\"https://example.com/callback\"]")
  private List<String> allowRedirectUris;

  /** 应用允许的所有 grant_type */
  @Schema(
      description = "应用允许的所有 grant_type",
      example = "[\"authorization_code\",\"refresh_token\"]")
  private List<String> allowGrantTypes;

  /** 应用主体id */
  @Schema(description = "应用主体 ID", example = "1000001")
  private String subjectId;

  /** 此应用Access-Token 保存的时间（单位：秒） */
  @Schema(description = "此应用 Access-Token 保存的时间（单位：秒）", example = "7200")
  private Long accessTokenTimeout;

  /** 此应用Refresh-Token 保存的时间（单位：秒） */
  @Schema(description = "此应用 Refresh-Token 保存的时间（单位：秒）", example = "2592000")
  private Long refreshTokenTimeout;

  /** 此应用Client-Token 保存的时间（单位：秒） */
  @Schema(description = "此应用 Client-Token 保存的时间（单位：秒）", example = "7200")
  private Long clientTokenTimeout;

  /** 此应用单个用户最多同时存在的 Access-Token 数量 */
  @Schema(description = "此应用单个用户最多同时存在的 Access-Token 数量", example = "12")
  private Integer maxAccessTokenCount;

  /** 此应用单个用户最多同时存在的 Refresh-Token 数量 */
  @Schema(description = "此应用单个用户最多同时存在的 Refresh-Token 数量", example = "12")
  private Integer maxRefreshTokenCount;

  /** 此应用最多同时存在的 Client-Token 数量 */
  @Schema(description = "此应用最多同时存在的 Client-Token 数量", example = "12")
  private Integer maxClientTokenCount;

  /** 是否在每次 Refresh-Token 刷新 Access-Token 时，产生一个新的 Refresh-Token */
  @Schema(
      description = "是否在每次 Refresh-Token 刷新 Access-Token 时产生一个新的 Refresh-Token",
      example = "yes")
  private YesNoEnum isNewRefresh;

  /** 是否允许此应用自动确认授权 （高危配置，禁止向不被信任的第三方开启此选项） */
  @Schema(description = "是否允许此应用自动确认授权；高危配置，禁止向不被信任的第三方开启此选项", example = "no")
  private YesNoEnum isAutoConfirm;

  public static ClientVO of(ClientEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    ClientVO vo = new ClientVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  public static List<ClientVO> of(Collection<ClientEntity> entities) {
    Assert.notNull(entities, "entity must not be null");

    return entities.stream().map(ClientVO::of).toList();
  }
}
