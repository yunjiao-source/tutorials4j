package tutorials4j.feature.upms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import tutorials4j.feature.upms.entity.AuthHistoryEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 认证历史数据仓储，提供预加载用户的分页查询。
 *
 * @author YunJiao Yang
 */
public interface AuthHistoryRepository extends BaseRepository<AuthHistoryEntity, String> {

  /**
   * 按条件分页查询认证历史，并预加载关联用户。
   *
   * @param spec 查询条件
   * @param pageable 分页参数
   * @return 认证历史分页结果
   */
  @Override
  @EntityGraph(attributePaths = {"user"})
  Page<AuthHistoryEntity> findAll(Specification<AuthHistoryEntity> spec, Pageable pageable);
}
