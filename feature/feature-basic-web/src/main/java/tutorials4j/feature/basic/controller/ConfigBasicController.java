package tutorials4j.feature.basic.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.basic.entity.ConfigEntity;
import tutorials4j.feature.basic.model.ConfigCreateDTO;
import tutorials4j.feature.basic.model.ConfigUpdateDTO;
import tutorials4j.feature.basic.model.ConfigVO;
import tutorials4j.feature.basic.service.ConfigQuery;
import tutorials4j.feature.basic.service.ConfigService;

/**
 * 系统配置基础接口控制器，提供配置的增删改查、按编码查询、按分类查询启用配置和分页查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/basic/configs")
@RequiredArgsConstructor
public class ConfigBasicController {
  private final ConfigService configService;

  /**
   * 创建系统配置。
   *
   * @param dto 配置创建传输对象
   * @return 创建后的配置视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping("create")
  @ResponseStatus(HttpStatus.CREATED)
  public ConfigVO create(@Valid @RequestBody ConfigCreateDTO dto) {
    ConfigEntity entity = configService.create(dto);
    return ConfigVO.of(entity);
  }

  /**
   * 更新指定系统配置。
   *
   * @param id 配置主键
   * @param dto 配置更新传输对象
   * @return 更新后的配置视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 配置不存在时抛出
   */
  @PutMapping("{config-id}")
  public ConfigVO update(
      @PathVariable("config-id") String id, @Valid @RequestBody ConfigUpdateDTO dto) {
    ConfigEntity entity = configService.update(id, dto);
    return ConfigVO.of(entity);
  }

  /**
   * 删除指定系统配置。
   *
   * @param id 配置主键
   */
  @DeleteMapping("{config-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("config-id") String id) {
    configService.delete(id);
  }

  /**
   * 按主键查询系统配置。
   *
   * @param id 配置主键
   * @return 配置视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 配置不存在时抛出
   */
  @GetMapping("{config-id}")
  public ConfigVO getById(@PathVariable("config-id") String id) {
    ConfigEntity entity = configService.fetchById(id);
    return ConfigVO.of(entity);
  }

  /**
   * 按配置编码查询系统配置。
   *
   * @param code 配置编码
   * @return 配置视图，不存在时返回 null
   */
  @GetMapping("/by-code/{config-code}")
  public ConfigVO getByCode(@PathVariable("config-code") String code) {
    return configService.getConfigRepository().findByCode(code).map(ConfigVO::of).orElse(null);
  }

  /**
   * 查询指定分类下已启用的系统配置。
   *
   * @param category 配置分类
   * @return 已启用的配置视图列表
   * @throws IllegalArgumentException category 为 null 时抛出
   */
  @GetMapping("/by-category/{config-category}")
  public List<ConfigVO> getValidByCategory(@PathVariable("config-category") String category) {
    return configService.findValidByCategory(category).stream().map(ConfigVO::of).toList();
  }

  /**
   * 分页查询系统配置。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 配置分页结果
   */
  @GetMapping("page")
  public PagedModel<ConfigVO> getByPage(ConfigQuery query, Pageable pageable) {
    Page<ConfigEntity> entities = configService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(ConfigVO::of));
  }
}
