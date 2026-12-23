package tutorials4j.feature.basic.repository;

import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import tutorials4j.feature.basic.entity.DictDataEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 字典数据实体的数据访问仓库。
 *
 * @author Yun Jiao
 */
public interface DictDataRepository extends BaseRepository<DictDataEntity, String> {

  /**
   * 按条件分页查询字典数据，并预加载所属字典类型关联。
   *
   * @param spec 查询条件（可为 null）
   * @param pageable 分页参数
   * @return 字典数据分页结果
   */
  @Override
  @EntityGraph(attributePaths = {"dictType"})
  Page<DictDataEntity> findAll(Specification<DictDataEntity> spec, Pageable pageable);

  /**
   * 查询指定字典类型下启用状态属于给定集合的字典数据。
   *
   * @param dictTypeId 字典类型主键
   * @param allEnabled 启用状态集合
   * @return 符合条件的字典数据列表
   */
  List<DictDataEntity> findByDictTypeIdAndEnabledIn(String dictTypeId, Set<YesNoEnum> allEnabled);

  /**
   * 统计指定字典类型下的字典数据数量。
   *
   * @param dictTypeId 字典类型主键
   * @return 字典数据数量
   */
  long countByDictTypeId(String dictTypeId);

  /**
   * 查询指定字典类型下的全部字典数据。
   *
   * @param dictTypeId 字典类型主键
   * @return 该字典类型下的字典数据列表
   */
  List<DictDataEntity> findByDictTypeId(String dictTypeId);
}
