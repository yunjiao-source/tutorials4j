package tutorials4j.toolkit.data.hibernate.domain;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tutorials4j.toolkit.data.domain.Entity;

/**
 * 基于 {@link BaseQuery} 的查询仓储接口。
 *
 * <p>提供列表查询、计数与分页查询能力，查询条件由 {@link BaseQuery} 构建。
 *
 * @param <E> 实体类型
 * @author Yun Jiao
 */
public interface QueryRepository<E extends Entity> {
  /**
   * 按查询条件查询实体列表。
   *
   * @param query 查询条件
   * @return 实体列表
   */
  List<E> findAll(BaseQuery<E> query);

  /**
   * 按查询条件统计实体数量。
   *
   * @param query 查询条件
   * @return 符合条件的记录数
   */
  long count(BaseQuery<E> query);

  /**
   * 按查询条件分页查询实体。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 分页结果
   */
  Page<E> findAll(BaseQuery<E> query, Pageable pageable);
}
