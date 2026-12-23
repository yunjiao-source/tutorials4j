package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.BasicFeatureConsts.CACHEABLE_DICT_DATA;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.basic.entity.DictDataEntity;
import tutorials4j.feature.basic.model.DictDataDTO;
import tutorials4j.feature.basic.model.DictDataVO;
import tutorials4j.feature.basic.repository.DictDataRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 字典数据业务服务，提供字典数据的新增、更新、删除、分页查询以及按字典类型查询的能力。
 *
 * @author Yun Jiao
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class DictDataService implements BaseService<DictDataEntity, String> {
  private final DictDataRepository dictDataRepository;

  /**
   * 获取字典数据数据访问仓库。
   *
   * @return 字典数据 Repository
   */
  @Override
  public BaseRepository<DictDataEntity, String> getRepository() {
    return dictDataRepository;
  }

  /**
   * 创建字典数据；父节点 ID 非空时查询并关联父节点。
   *
   * @param dto 字典数据传输对象
   * @return 保存后的字典数据实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 父字典数据不存在时抛出
   */
  public DictDataEntity create(@Valid DictDataDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    DictDataEntity entity = new DictDataEntity();
    BeanUtils.copyProperties(dto, entity);
    if (StringUtils.isNotBlank(dto.getParentId())) {
      DictDataEntity parentEntity = this.fetchById(dto.getParentId());
      entity.setParent(parentEntity);
    }
    return dictDataRepository.save(entity);
  }

  /**
   * 更新指定字典数据。
   *
   * @param id 字典数据主键
   * @param dto 字典数据传输对象
   * @return 更新后的字典数据实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典数据不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public DictDataEntity update(String id, @Valid DictDataDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    DictDataEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return dictDataRepository.save(entity);
  }

  /**
   * 删除指定字典数据，字典数据不存在时不做处理。
   *
   * @param id 字典数据主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    dictDataRepository.findById(id).ifPresent(dictDataRepository::delete);
  }

  /**
   * 查询指定字典类型下的全部字典数据，并缓存查询结果。
   *
   * @param dictTypeId 字典类型主键
   * @return 字典数据视图列表
   */
  @Cacheable(value = CACHEABLE_DICT_DATA, key = "#dictTypeId")
  public List<DictDataVO> findByDictTypeId(String dictTypeId) {
    List<DictDataEntity> dictDataEntities = dictDataRepository.findByDictTypeId(dictTypeId);
    return new ArrayList<>(DictDataVO.of(dictDataEntities));
  }
}
