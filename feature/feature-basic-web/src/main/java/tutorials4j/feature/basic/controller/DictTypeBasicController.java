package tutorials4j.feature.basic.controller;

import cn.hutool.core.lang.tree.Tree;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import tutorials4j.feature.basic.entity.DictTypeEntity;
import tutorials4j.feature.basic.model.DictDataVO;
import tutorials4j.feature.basic.model.DictTypeDTO;
import tutorials4j.feature.basic.model.DictTypeVO;
import tutorials4j.feature.basic.service.DictDataService;
import tutorials4j.feature.basic.service.DictTypeQuery;
import tutorials4j.feature.basic.service.DictTypeService;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典类型基础接口控制器，提供字典类型及其字典数据的增删改查、树形查询、按编码查询和批量映射查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/basic/dict-type")
@RequiredArgsConstructor
public class DictTypeBasicController {
  private final DictTypeService dictTypeService;
  private final DictDataService dictDataService;

  /**
   * 创建字典类型。
   *
   * @param dto 字典类型传输对象
   * @return 创建后的字典类型视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public DictTypeVO create(@Valid @RequestBody DictTypeDTO dto) {
    DictTypeEntity entity = dictTypeService.create(dto);
    return DictTypeVO.of(entity);
  }

  /**
   * 更新指定字典类型。
   *
   * @param id 字典类型主键
   * @param dto 字典类型传输对象
   * @return 更新后的字典类型视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典类型不存在时抛出
   */
  @PutMapping("{dict-type-id}")
  public DictTypeVO update(
      @PathVariable("dict-type-id") String id, @Valid @RequestBody DictTypeDTO dto) {
    DictTypeEntity entity = dictTypeService.update(id, dto);
    return DictTypeVO.of(entity);
  }

  /**
   * 删除指定字典类型。
   *
   * @param id 字典类型主键
   */
  @DeleteMapping("{dict-type-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("dict-type-id") String id) {
    dictTypeService.delete(id);
  }

  /**
   * 按主键查询字典类型。
   *
   * @param id 字典类型主键
   * @return 字典类型视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典类型不存在时抛出
   */
  @GetMapping("{dict-type-id}")
  public DictTypeVO getById(@PathVariable("dict-type-id") String id) {
    DictTypeEntity entity = dictTypeService.fetchById(id);
    return DictTypeVO.of(entity);
  }

  /**
   * 分页查询字典类型。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 字典类型分页结果
   */
  @GetMapping("page")
  public PagedModel<DictTypeVO> getByPage(DictTypeQuery query, Pageable pageable) {
    Page<DictTypeEntity> entities = dictTypeService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(DictTypeVO::of));
  }

  /**
   * 查询根字典类型列表。
   *
   * @param query 查询条件，方法会将 allRoot 设置为 yes
   * @return 根字典类型视图列表
   */
  @GetMapping("root")
  public List<DictTypeVO> getRoot(DictTypeQuery query) {
    query.setAllRoot(YesNoEnum.yes);
    List<DictTypeEntity> entities = dictTypeService.findAll(query);
    return DictTypeVO.of(entities);
  }

  /**
   * 查询指定字典类型的直接子类型列表。
   *
   * @param id 父字典类型主键
   * @param query 查询条件，方法会设置 parentId 并将 allRoot 设置为 no
   * @return 子字典类型视图列表
   */
  @GetMapping("{dict-type-id}/children")
  public List<DictTypeVO> getChildren(
      @PathVariable("dict-type-id") String id, DictTypeQuery query) {
    query.setParentId(id);
    query.setAllRoot(YesNoEnum.no);
    List<DictTypeEntity> entities = dictTypeService.findAll(query);
    return DictTypeVO.of(entities);
  }

  /**
   * 以树形结构查询字典类型。
   *
   * @param query 查询条件
   * @return 字典类型树形节点列表
   */
  @GetMapping("tree")
  public List<Tree<String>> getTree(DictTypeQuery query) {
    List<DictTypeEntity> entities = dictTypeService.findAll(query);
    return DictTypeVO.toTree(DictTypeVO.of(entities));
  }

  /**
   * 按字典类型主键查询其字典数据。
   *
   * @param id 字典类型主键
   * @return 字典数据视图列表
   */
  @GetMapping("/by-id/{dict-type-id}/dict-data")
  public List<DictDataVO> getDictDataById(@PathVariable("dict-type-id") String id) {
    return dictDataService.findByDictTypeId(id);
  }

  /**
   * 按字典类型编码查询其字典数据。
   *
   * @param code 字典类型编码
   * @return 字典数据视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典类型不存在时抛出
   */
  @GetMapping("/by-code/{dict-type-code}/dict-data")
  public List<DictDataVO> getDictDataByCode(@PathVariable("dict-type-code") String code) {
    DictTypeEntity dictTypeEntity = dictTypeService.findByCode(code);

    return getDictDataById(dictTypeEntity.getId());
  }

  /**
   * 按字典类型主键查询树形字典数据。
   *
   * @param id 字典类型主键
   * @return 字典数据树形节点列表
   */
  @GetMapping("/by-id/{dict-type-id}/dict-data/tree")
  public List<Tree<String>> getDictDataTreeById(@PathVariable("dict-type-id") String id) {
    List<DictDataVO> vos = getDictDataById(id);
    return DictDataVO.toTree(vos);
  }

  /**
   * 按字典类型编码查询树形字典数据。
   *
   * @param code 字典类型编码
   * @return 字典数据树形节点列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 字典类型不存在时抛出
   */
  @GetMapping("/by-code/{dict-type-code}/dict-data/tree")
  public List<Tree<String>> getDictDataTreeByCode(@PathVariable("dict-type-code") String code) {
    List<DictDataVO> vos = getDictDataByCode(code);
    return DictDataVO.toTree(vos);
  }

  /**
   * 查询全部字典类型及其字典数据，并按字典类型编码建立映射。
   *
   * @return 字典类型编码到该类型下字典数据列表的映射
   */
  @GetMapping("/all-with-map")
  public Map<String, List<DictDataVO>> getAllWithMap() {
    List<DictTypeEntity> entities = dictTypeService.getDictTypeRepository().findAllAndFetch();

    Map<String, List<DictDataVO>> resultMap = new HashMap<>();
    for (DictTypeEntity entity : entities) {
      resultMap.put(entity.getCode(), DictDataVO.of(entity.getDictDataList()));
    }
    return resultMap;
  }

  /**
   * 获取字典数据版本号。
   *
   * @return 版本号，当前固定返回 0
   */
  @GetMapping("/version")
  public Integer getVersion() {
    return 0;
  }
}
