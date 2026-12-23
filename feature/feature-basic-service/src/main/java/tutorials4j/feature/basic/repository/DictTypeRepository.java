package tutorials4j.feature.basic.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import tutorials4j.feature.basic.entity.DictTypeEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 字典类型实体的数据访问仓库。
 *
 * @author Yun Jiao
 */
public interface DictTypeRepository extends BaseRepository<DictTypeEntity, String> {

  /**
   * 按字典类型编码查询字典类型。
   *
   * @param code 字典类型编码
   * @return 字典类型实体（可能为空）
   */
  Optional<DictTypeEntity> findByCode(String code);

  /**
   * 查询全部字典类型，并一并加载各字典类型下的字典数据列表。
   *
   * @return 包含字典数据列表的字典类型列表
   */
  @EntityGraph(attributePaths = "dictDataList")
  @Query("select t1 from DictTypeEntity t1")
  List<DictTypeEntity> findAllAndFetch();
}
