package tutorials4j.feature.upms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.feature.core.model.AuthStatus;
import tutorials4j.toolkit.data.hibernate.domain.BaseIdEntity;

/**
 * 用户认证历史实体，对应表 upms_auth_history，记录登录来源、终端信息与认证结果。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Entity
@Table(
    name = "upms_auth_history",
    indexes = {@Index(name = "upms_client_idx1", columnList = "user_id")})
public class AuthHistoryEntity extends BaseIdEntity<String> {
  /** 登录 IP 地址 */
  @Column private String ipAddress;

  /** 登录所在地区 */
  @Column private String region;

  /** 登录终端平台 */
  @Column private String platform;

  /** 登录浏览器 */
  @Column private String browser;

  /** 认证状态 */
  @Column
  @Enumerated(EnumType.STRING)
  private AuthStatus authStatus;

  /** 认证时间 */
  @Column private Instant createdTime;

  /** 关联用户标识 */
  @Column(name = "user_id", insertable = false, updatable = false)
  private String userId;

  /** 关联用户 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "user_id",
      nullable = false,
      foreignKey = @ForeignKey(name = "upms_auth_history_fk1"))
  private UserEntity user;
}
