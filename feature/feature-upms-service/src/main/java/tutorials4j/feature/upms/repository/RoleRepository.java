package tutorials4j.feature.upms.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 角色数据仓储，提供角色与用户、权限的预加载查询以及按编码查询。
 *
 * @author YunJiao Yang
 */
public interface RoleRepository extends BaseRepository<RoleEntity, String> {
  /**
   * 按主键查询角色并预加载用户集合。
   *
   * @param id 角色主键
   * @return 包含角色的 Optional，不存在时为空
   */
  @Query("select distinct t1 from RoleEntity t1 left join fetch t1.users where t1.id = :id")
  Optional<RoleEntity> findWithUsersById(@Param("id") String id);

  /**
   * 按角色编码查询并预加载权限集合；enabled 参数当前未参与查询条件。
   *
   * @param code 角色编码
   * @param enabled 启用状态
   * @return 包含角色的 Optional，不存在时为空
   */
  @Query(
      "select distinct t1 from RoleEntity t1 left join fetch t1.permissions where t1.code = :code")
  Optional<RoleEntity> findWithPermissionByCodeAAndEnabled(
      @Param("code") String code, @Param("enabled") YesNoEnum enabled);

  /**
   * 按角色编码查询角色。
   *
   * @param code 角色编码
   * @return 包含角色的 Optional，不存在时为空
   */
  Optional<RoleEntity> findByCode(String code);

  /**
   * 统计指定角色编码的角色数量。
   *
   * @param code 角色编码
   * @return 角色数量
   */
  long countByCode(String code);

  /**
   * 按角色编码集合查询角色。
   *
   * @param codes 角色编码集合
   * @return 角色集合
   */
  Set<RoleEntity> findByCodeIn(Collection<String> codes);
}
