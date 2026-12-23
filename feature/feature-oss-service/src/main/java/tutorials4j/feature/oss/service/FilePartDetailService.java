package tutorials4j.feature.oss.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tutorials4j.feature.oss.entity.FilePartDetailEntity;
import tutorials4j.feature.oss.repository.FilePartDetailRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 对象存储文件分片详情服务，负责分片记录的基础 CRUD。
 *
 * @author Yun Jiao
 */
@Service
@RequiredArgsConstructor
public class FilePartDetailService implements BaseService<FilePartDetailEntity, String> {

  private final FilePartDetailRepository filePartDetailRepository;

  /**
   * 获取文件分片详情数据仓库。
   *
   * @return 文件分片详情数据仓库
   */
  @Override
  public BaseRepository<FilePartDetailEntity, String> getRepository() {
    return filePartDetailRepository;
  }
}
