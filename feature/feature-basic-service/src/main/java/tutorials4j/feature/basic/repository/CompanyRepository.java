package tutorials4j.feature.basic.repository;

import static tutorials4j.feature.basic.BasicFeatureConsts.CACHEABLE_COMPANY;

import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import tutorials4j.feature.basic.entity.CompanyEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 公司实体的数据访问仓库。
 *
 * @author Yun Jiao
 */
public interface CompanyRepository extends BaseRepository<CompanyEntity, String> {

  /**
   * 按组织编码查询公司，并缓存查询结果。
   *
   * @param organizeCode 组织编码
   * @return 公司实体（可能为空）
   */
  @Cacheable(value = CACHEABLE_COMPANY, key = "#organizeCode")
  Optional<CompanyEntity> findByOrganizeCode(String organizeCode);
}
