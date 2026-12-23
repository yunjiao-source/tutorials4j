package tutorials4j.feature.upms.repository;

import static tutorials4j.feature.upms.UpmsFeatureConsts.CACHEABLE_CLIENT;

import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 客户端数据仓储，提供按客户端标识的查询与计数。
 *
 * @author YunJiao Yang
 */
public interface ClientRepository extends BaseRepository<ClientEntity, String> {
  /**
   * 按客户端标识查询客户端，查询结果按客户端标识缓存。
   *
   * @param clientId 客户端标识
   * @return 包含客户端的 Optional，不存在时为空
   */
  @Cacheable(value = CACHEABLE_CLIENT, key = "#clientId")
  Optional<ClientEntity> findByClientId(String clientId);

  /**
   * 统计指定客户端标识的客户端数量。
   *
   * @param clientId 客户端标识
   * @return 客户端数量
   */
  long countByClientId(String clientId);
}
