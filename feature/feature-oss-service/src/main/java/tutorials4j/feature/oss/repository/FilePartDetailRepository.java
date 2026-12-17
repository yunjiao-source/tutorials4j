package tutorials4j.feature.oss.repository;

import java.util.List;
import org.springframework.stereotype.Repository;
import tutorials4j.feature.oss.entity.FilePartDetailEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Repository
public interface FilePartDetailRepository extends BaseRepository<FilePartDetailEntity, String> {

  /**
   * 根据上传ID查询所有分片记录。
   *
   * @param uploadId 上传ID
   * @return 分片列表
   */
  List<FilePartDetailEntity> findByUploadId(String uploadId);
}
