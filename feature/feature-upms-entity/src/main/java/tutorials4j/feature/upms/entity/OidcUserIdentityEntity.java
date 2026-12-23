package tutorials4j.feature.upms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.data.convert.MapAttributeConverter;
import tutorials4j.toolkit.data.hibernate.domain.BaseIdEntity;

/**
 * OIDC 用户身份实体，对应表 upms_oidc_user_identity，维护用户在客户端下的 openid、unionid 及附属属性映射。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
@Entity
@Table(
    name = "upms_oidc_user_identity",
    uniqueConstraints = {
      @UniqueConstraint(name = "upms_oidc_user_identity_uni0", columnNames = "user_id,client_id"),
      @UniqueConstraint(name = "upms_oidc_user_identity_uni1", columnNames = "user_id,subject_id")
    })
public class OidcUserIdentityEntity extends BaseIdEntity<String> {
  /** 用户标识 */
  @Column(nullable = false)
  private String userId;

  /** 客户端标识 */
  @Column private String clientId;

  /** 主体标识 */
  @Column private String subjectId;

  /** 标识前缀 */
  @Column(nullable = false)
  private String prefix;

  /** OpenID */
  @Column private String openId;

  /** UnionID */
  @Column private String unionId;

  /** 创建时间 */
  @Column private Instant createTime;

  /** 附属属性映射 */
  @Column
  @Convert(converter = MapAttributeConverter.class)
  private Map<String, String> attrMap = new HashMap<>();
}
