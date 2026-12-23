package tutorials4j.feature.oss.repository;

import java.util.List;
import tutorials4j.feature.oss.entity.FilePartDetailEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;

/**
 * 对象存储文件分片详情数据访问接口，提供按上传 ID 查询分片记录的能力。
 *
 * @author Yun Jiao
 */
public interface FilePartDetailRepository extends BaseRepository<FilePartDetailEntity, String> {

  /**
   * 根据上传ID查询所有分片记录。
   *
   * @param uploadId 上传ID
   * @return 分片列表
   */
  List<FilePartDetailEntity> findByUploadId(String uploadId);
}
