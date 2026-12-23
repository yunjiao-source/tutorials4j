package tutorials4j.feature.oss.repository;

import java.util.Optional;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 对象存储文件详情数据访问接口，提供按访问地址查询文件记录的能力。
 *
 * @author Yun Jiao
 */
public interface FileDetailRepository extends BaseRepository<FileDetailEntity, String> {

  /**
   * 根据文件URL查询记录。
   *
   * @param url 文件访问地址
   * @return 文件实体Optional
   */
  Optional<FileDetailEntity> findByUrl(String url);
}
