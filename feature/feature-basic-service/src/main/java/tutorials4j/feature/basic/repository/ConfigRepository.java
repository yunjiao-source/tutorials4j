package tutorials4j.feature.basic.repository;

import java.util.List;
import java.util.Optional;
import tutorials4j.feature.basic.entity.ConfigEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 系统配置实体的数据访问仓库。
 *
 * @author Yun Jiao
 */
public interface ConfigRepository extends BaseRepository<ConfigEntity, String> {

  /**
   * 按配置编码查询配置。
   *
   * @param code 配置编码
   * @return 配置实体（可能为空）
   */
  Optional<ConfigEntity> findByCode(String code);

  /**
   * 按配置分类查询配置列表。
   *
   * @param category 配置分类
   * @return 该分类下的配置实体列表
   */
  List<ConfigEntity> findByCategory(String category);
}
