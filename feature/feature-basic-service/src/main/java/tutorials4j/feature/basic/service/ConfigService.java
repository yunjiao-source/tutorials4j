package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.BasicFeatureConsts.CACHEABLE_CONFIG;

import jakarta.validation.Valid;
import java.util.List;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.basic.entity.ConfigEntity;
import tutorials4j.feature.basic.model.ConfigCreateDTO;
import tutorials4j.feature.basic.model.ConfigUpdateDTO;
import tutorials4j.feature.basic.repository.ConfigRepository;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 系统配置业务服务，提供配置的新增、更新、删除、分页查询以及按分类查询启用配置的能力。
 *
 * @author Yun Jiao
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class ConfigService implements BaseService<ConfigEntity, String> {
  private final ConfigRepository configRepository;

  /**
   * 获取系统配置数据访问仓库。
   *
   * @return 配置 Repository
   */
  @Override
  public BaseRepository<ConfigEntity, String> getRepository() {
    return configRepository;
  }

  /**
   * 创建系统配置。
   *
   * @param dto 配置创建传输对象
   * @return 保存后的配置实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  public ConfigEntity create(@Valid ConfigCreateDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    ConfigEntity entity = new ConfigEntity();
    BeanUtils.copyProperties(dto, entity);

    return configRepository.save(entity);
  }

  /**
   * 更新指定系统配置。
   *
   * @param id 配置主键
   * @param dto 配置更新传输对象
   * @return 更新后的配置实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 配置不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public ConfigEntity update(String id, @Valid ConfigUpdateDTO dto) {
    Assert.notNull(dto, "model must not be null");

    ConfigEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return configRepository.save(entity);
  }

  /**
   * 删除指定系统配置，配置不存在时不做处理。
   *
   * @param id 配置主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    configRepository.findById(id).ifPresent(configRepository::delete);
  }

  /**
   * 查询指定分类下已启用的配置，并缓存查询结果。
   *
   * @param category 配置分类
   * @return 该分类下已启用的配置列表
   * @throws IllegalArgumentException category 为 null 时抛出
   */
  @Cacheable(value = CACHEABLE_CONFIG, key = "#category")
  public List<ConfigEntity> findValidByCategory(String category) {
    Assert.notNull(category, "category must not be null");

    ConfigQuery query = ConfigQuery.builder().category(category).enabled(YesNoEnum.yes).build();
    return findAll(query);
  }
}
