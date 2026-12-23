package tutorials4j.feature.basic.controller;

import jakarta.validation.Valid;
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
import tutorials4j.feature.basic.entity.DictDataEntity;
import tutorials4j.feature.basic.model.DictDataDTO;
import tutorials4j.feature.basic.model.DictDataVO;
import tutorials4j.feature.basic.service.DictDataQuery;
import tutorials4j.feature.basic.service.DictDataService;

/**
 * 字典数据基础接口控制器，提供字典数据的增删改查和分页查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/basic/dict-data")
@RequiredArgsConstructor
public class DictDataBasicController {
  private final DictDataService dictDataService;

  /**
   * 创建字典数据。
   *
   * @param dto 字典数据传输对象
   * @return 创建后的字典数据视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public DictDataVO create(@Valid @RequestBody DictDataDTO dto) {
    DictDataEntity entity = dictDataService.create(dto);
    return DictDataVO.of(entity);
  }

  /**
   * 更新指定字典数据。
   *
   * @param id 字典数据主键
   * @param dto 字典数据传输对象
   * @return 更新后的字典数据视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典数据不存在时抛出
   */
  @PutMapping("{dict-data-id}")
  public DictDataVO update(
      @PathVariable("dict-data-id") String id, @Valid @RequestBody DictDataDTO dto) {
    DictDataEntity entity = dictDataService.update(id, dto);
    return DictDataVO.of(entity);
  }

  /**
   * 删除指定字典数据。
   *
   * @param id 字典数据主键
   */
  @DeleteMapping("{dict-data-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("dict-data-id") String id) {
    dictDataService.delete(id);
  }

  /**
   * 按主键查询字典数据。
   *
   * @param id 字典数据主键
   * @return 字典数据视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典数据不存在时抛出
   */
  @GetMapping("{dict-data-id}")
  public DictDataVO getById(@PathVariable("dict-data-id") String id) {
    DictDataEntity entity = dictDataService.fetchById(id);
    return DictDataVO.of(entity);
  }

  /**
   * 分页查询字典数据。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 字典数据分页结果
   */
  @GetMapping("page")
  public PagedModel<DictDataVO> getByPage(DictDataQuery query, Pageable pageable) {
    Page<DictDataEntity> entities = dictDataService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(DictDataVO::withDictType));
  }
}
