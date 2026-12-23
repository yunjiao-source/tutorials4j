package tutorials4j.feature.basic.service;

import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.basic.entity.DictTypeEntity;
import tutorials4j.feature.basic.model.DictTypeDTO;
import tutorials4j.feature.basic.repository.DictTypeRepository;
import tutorials4j.toolkit.data.exception.DataErrorCode;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 字典类型业务服务，提供字典类型的新增、更新、删除、分页查询以及按编码查询的能力。
 *
 * @author Yun Jiao
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class DictTypeService implements BaseService<DictTypeEntity, String> {
  private final DictTypeRepository dictTypeRepository;

  /**
   * 获取字典类型数据访问仓库。
   *
   * @return 字典类型 Repository
   */
  @Override
  public BaseRepository<DictTypeEntity, String> getRepository() {
    return dictTypeRepository;
  }

  /**
   * 创建字典类型；父节点 ID 非空时查询并关联父节点。
   *
   * @param dto 字典类型传输对象
   * @return 保存后的字典类型实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 父字典类型不存在时抛出
   */
  public DictTypeEntity create(@Valid DictTypeDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    DictTypeEntity entity = new DictTypeEntity();
    BeanUtils.copyProperties(dto, entity);
    if (StringUtils.isNotBlank(dto.getParentId())) {
      DictTypeEntity parentEntity = this.fetchById(dto.getParentId());
      entity.setParent(parentEntity);
    }
    return dictTypeRepository.save(entity);
  }

  /**
   * 更新指定字典类型。
   *
   * @param id 字典类型主键
   * @param dto 字典类型传输对象
   * @return 更新后的字典类型实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典类型不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public DictTypeEntity update(String id, @Valid DictTypeDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    DictTypeEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return dictTypeRepository.save(entity);
  }

  /**
   * 删除指定字典类型，字典类型不存在时不做处理。
   *
   * @param id 字典类型主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    dictTypeRepository.findById(id).ifPresent(dictTypeRepository::delete);
  }

  /**
   * 按编码查询字典类型，不存在时抛出异常。
   *
   * @param code 字典类型编码
   * @return 字典类型实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 未找到对应字典类型时抛出
   */
  public DictTypeEntity findByCode(String code) {
    return dictTypeRepository
        .findByCode(code)
        .orElseThrow(() -> DataErrorCode.FIND_ENTITY_NOT_EXISTS.throwed().param("code", code));
  }
}
