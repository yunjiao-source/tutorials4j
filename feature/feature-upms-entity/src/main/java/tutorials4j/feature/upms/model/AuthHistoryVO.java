package tutorials4j.feature.upms.model;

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
@Getter
@Setter
public class AuthHistoryVO extends BaseIdVO<String> {
  /** 登录 IP 地址 */
  private String ipAddress;

  /** 登录所在地区 */
  private String region;

  /** 登录终端平台 */
  private String platform;

  /** 登录浏览器 */
  private String browser;

  /** 认证状态 */
  private AuthStatus authStatus;

  /** 认证时间 */
  private Instant createdTime;

  /** 关联用户 */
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
