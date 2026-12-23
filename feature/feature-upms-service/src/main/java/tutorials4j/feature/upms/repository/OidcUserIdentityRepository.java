package tutorials4j.feature.upms.repository;

import java.util.Optional;
import tutorials4j.feature.upms.entity.OidcUserIdentityEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * OIDC 用户身份数据仓储，提供按用户与客户端或主体标识的查询。
 *
 * @author YunJiao Yang
 */
public interface OidcUserIdentityRepository extends BaseRepository<OidcUserIdentityEntity, String> {
  /**
   * 按用户主键与客户端标识查询身份记录。
   *
   * @param userId 用户主键
   * @param clientId 客户端标识
   * @return 包含身份记录的 Optional，不存在时为空
   */
  Optional<OidcUserIdentityEntity> findByUserIdAndClientId(String userId, String clientId);

  /**
   * 按用户主键与主体标识查询身份记录。
   *
   * @param userId 用户主键
   * @param subjectId 主体标识
   * @return 包含身份记录的 Optional，不存在时为空
   */
  Optional<OidcUserIdentityEntity> findByUserIdAndSubjectId(String userId, String subjectId);
}
