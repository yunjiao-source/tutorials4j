package tutorials4j.feature.upms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import tutorials4j.feature.upms.entity.OrganizeEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 组织数据仓储，提供预加载父组织的分页查询。
 *
 * @author YunJiao Yang
 */
public interface OrganizeRepository extends BaseRepository<OrganizeEntity, String> {
  /**
   * 按条件分页查询组织，并预加载父组织。
   *
   * @param spec 查询条件
   * @param pageable 分页参数
   * @return 组织分页结果
   */
  @Override
  @EntityGraph(attributePaths = {"parent"})
  Page<OrganizeEntity> findAll(Specification<OrganizeEntity> spec, Pageable pageable);
}
