package tutorials4j.feature.oss.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tutorials4j.feature.oss.entity.FileDetailEntity;
import tutorials4j.feature.oss.repository.FileDetailRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 对象存储文件详情服务，负责文件元数据的基础 CRUD 与分页查询。
 *
 * @author Yun Jiao
 */
@Service
@RequiredArgsConstructor
public class FileDetailService implements BaseService<FileDetailEntity, String> {

  private final FileDetailRepository fileDetailRepository;

  /**
   * 获取文件详情数据仓库。
   *
   * @return 文件详情数据仓库
   */
  @Override
  public BaseRepository<FileDetailEntity, String> getRepository() {
    return fileDetailRepository;
  }

  /**
   * 根据查询条件和分页参数进行分页查询。
   *
   * @param query 查询条件
   * @param pageable 分页信息
   * @return 文件实体分页结果
   */
  public Page<FileDetailEntity> findByPage(FileDetailQuery query, Pageable pageable) {
    return fileDetailRepository.findAll(query.buildSpecification(), pageable);
  }
}
