package tutorials4j.feature.oss.repository;

import java.util.Optional;
import org.springframework.stereotype.Repository;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Repository
public interface FileDetailRepository extends BaseRepository<FileDetailEntity, String> {

  /**
   * 根据文件URL查询记录。
   *
   * @param url 文件访问地址
   * @return 文件实体Optional
   */
  Optional<FileDetailEntity> findByUrl(String url);
}
