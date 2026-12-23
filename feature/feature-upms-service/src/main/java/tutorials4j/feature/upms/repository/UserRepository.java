package tutorials4j.feature.upms.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 用户数据仓储，提供按用户名查询、角色预加载及组织预加载的分页查询。
 *
 * @author YunJiao Yang
 */
public interface UserRepository extends BaseRepository<UserEntity, String> {

  /**
   * 按条件分页查询用户，并预加载所属组织。
   *
   * @param spec 查询条件
   * @param pageable 分页参数
   * @return 用户分页结果
   */
  @Override
  @EntityGraph(attributePaths = {"organize"})
  Page<UserEntity> findAll(Specification<UserEntity> spec, Pageable pageable);

  /**
   * 按用户名查询用户并预加载角色集合。
   *
   * @param username 用户名
   * @return 包含用户的 Optional，不存在时为空
   */
  @Query(
      "select distinct t1 from UserEntity t1 left join fetch t1.roles where t1.username = :username")
  Optional<UserEntity> findWithRolesByUsername(@Param("username") String username);

  /**
   * 按用户名查询用户。
   *
   * @param username 用户名
   * @return 包含用户的 Optional，不存在时为空
   */
  Optional<UserEntity> findByUsername(String username);

  /**
   * 统计指定用户名的用户数量。
   *
   * @param key 用户名
   * @return 用户数量
   */
  long countByUsername(String key);
}
