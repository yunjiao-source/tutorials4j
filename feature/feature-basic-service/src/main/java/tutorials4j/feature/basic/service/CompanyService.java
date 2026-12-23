package tutorials4j.feature.basic.service;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.basic.entity.CompanyEntity;
import tutorials4j.feature.basic.model.CompanyDTO;
import tutorials4j.feature.basic.repository.CompanyRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 公司业务服务，提供公司实体的新增、更新和删除操作。
 *
 * @author Yun Jiao
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class CompanyService implements BaseService<CompanyEntity, String> {
  private final CompanyRepository companyRepository;

  /**
   * 获取公司数据访问仓库。
   *
   * @return 公司 Repository
   */
  @Override
  public BaseRepository<CompanyEntity, String> getRepository() {
    return companyRepository;
  }

  /**
   * 创建公司。
   *
   * @param dto 公司传输对象
   * @return 保存后的公司实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  public CompanyEntity create(@Valid CompanyDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    CompanyEntity entity = new CompanyEntity();
    BeanUtils.copyProperties(dto, entity);

    return companyRepository.save(entity);
  }

  /**
   * 更新指定公司。
   *
   * @param id 公司主键
   * @param dto 公司传输对象
   * @return 更新后的公司实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 公司不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public CompanyEntity update(String id, @Valid CompanyDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    CompanyEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return companyRepository.save(entity);
  }

  /**
   * 删除指定公司，公司不存在时不做处理。
   *
   * @param id 公司主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    companyRepository.findById(id).ifPresent(companyRepository::delete);
  }
}
