package tutorials4j.feature.upms.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tutorials4j.feature.upms.entity.PermissionEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 权限数据仓储，提供权限与角色的预加载查询及按编码查询。
 *
 * @author YunJiao Yang
 */
public interface PermissionRepository extends BaseRepository<PermissionEntity, String> {
  /**
   * 按主键查询权限并预加载角色集合。
   *
   * @param id 权限主键
   * @return 包含权限的 Optional，不存在时为空
   */
  @Query("select distinct t1 from PermissionEntity t1 left join fetch t1.roles  where t1.id = :id")
  Optional<PermissionEntity> findWithRolesById(@Param("id") String id);

  /**
   * 按权限编码查询权限。
   *
   * @param code 权限编码
   * @return 包含权限的 Optional，不存在时为空
   */
  Optional<PermissionEntity> findByCode(String code);

  /**
   * 统计指定权限编码的权限数量。
   *
   * @param code 权限编码
   * @return 权限数量
   */
  long countByCode(String code);

  /**
   * 按权限编码集合查询权限。
   *
   * @param codes 权限编码集合
   * @return 权限集合
   */
  Set<PermissionEntity> findByCodeIn(Collection<String> codes);
}
