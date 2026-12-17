package tutorials4j.feature.oss.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tutorials4j.feature.oss.entity.FilePartDetailEntity;
import tutorials4j.feature.oss.repository.FilePartDetailRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * TODO
 *
 * @author Yun Jiao
 */
@Service
@RequiredArgsConstructor
public class FilePartDetailService implements BaseService<FilePartDetailEntity, String> {

  private final FilePartDetailRepository filePartDetailRepository;

  @Override
  public BaseRepository<FilePartDetailEntity, String> getRepository() {
    return filePartDetailRepository;
  }
}
