package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.core.model.AuthStatus;
import tutorials4j.feature.upms.entity.AuthHistoryEntity;
import tutorials4j.toolkit.data.domain.BaseIdVO;

/**
 * 认证历史视图对象，用于返回认证记录，并提供从实体转换及携带用户信息的方法。
 *
 * @author Yun Jiao
 */
@Schema(description = "认证历史视图对象，返回认证记录主键、登录 IP、地区、终端、浏览器、认证状态、认证时间及关联用户；分页查询通过 withUser 填充用户信息。")
@Getter
@Setter
public class AuthHistoryVO extends BaseIdVO<String> {
  /** 登录 IP 地址 */
  @Schema(description = "登录 IP 地址", example = "192.168.1.100")
  private String ipAddress;

  /** 登录所在地区 */
  @Schema(description = "登录所在地区", example = "中国 北京")
  private String region;

  /** 登录终端平台 */
  @Schema(description = "登录终端平台", example = "Windows 11")
  private String platform;

  /** 登录浏览器 */
  @Schema(description = "登录浏览器", example = "Chrome 131")
  private String browser;

  /** 认证状态 */
  @Schema(description = "认证状态：logout-退出登录、success-认证成功、fail-认证失败", example = "success")
  private AuthStatus authStatus;

  /** 认证时间 */
  @Schema(description = "认证时间，ISO-8601 格式", example = "2025-01-01T08:00:00Z")
  private Instant createdTime;

  /** 关联用户 */
  @Schema(description = "关联用户信息；分页查询通过 withUser 填充，用户不存在时为 null")
  private UserVO user;

  /**
   * 将认证历史实体转换为认证历史视图对象。
   *
   * @param entity 认证历史实体
   * @return 认证历史视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static AuthHistoryVO of(AuthHistoryEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    AuthHistoryVO vo = new AuthHistoryVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将认证历史实体转换为认证历史视图对象，并填充其关联用户信息。
   *
   * @param entity 认证历史实体
   * @return 包含关联用户信息的认证历史视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static AuthHistoryVO withUser(AuthHistoryEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    AuthHistoryVO vo = of(entity);
    if (entity.getUser() != null) {
      vo.setUser(UserVO.of(entity.getUser()));
    }
    return vo;
  }
}
