package tutorials4j.feature.basic.controller;

import cn.hutool.core.lang.tree.Tree;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "基础功能-字典类型", description = "字典类型基础接口：提供字典类型及其字典数据的增删改查、树形查询、按编码查询、批量映射查询和版本号查询。")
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
  @Operation(
      summary = "创建字典类型",
      description =
          "创建字典类型。请求体为 DictTypeDTO，name、code、isTree 必填（校验失败返回 400）；"
              + "parentId 非空时服务会按该主键查询父字典类型，父节点不存在时抛出 ErrorCodeException（422），"
              + "存在时建立父子关联；fullName 由实体持久化回调按父级完整名称拼接（无父级时为 name），"
              + "reserved、enabled 不在请求体中，由实体持久化回调分别默认为 no、yes。"
              + "保存成功后返回字典类型视图，HTTP 状态码为 201。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回创建后的字典类型视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（name、code 或 isTree 为空）"),
    @ApiResponse(responseCode = "422", description = "父字典类型不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public DictTypeVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "字典类型创建数据；name、code 与 isTree 必填",
              required = true)
          @RequestBody
          DictTypeDTO dto) {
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
  @Operation(
      summary = "更新字典类型",
      description =
          "按字典类型主键更新字典类型。请求体为 DictTypeDTO，name、code、isTree 必填（校验失败返回 400）；"
              + "先按主键查询字典类型，不存在时抛出 ErrorCodeException（422）；"
              + "存在时将请求体属性复制到实体并保存，返回更新后的字典类型视图；"
              + "实体 preUpdate 回调会按当前父级重新计算 fullName。"
              + "与创建不同，更新逻辑不会根据 parentId 重新查询并绑定父节点。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的字典类型视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（name、code 或 isTree 为空）"),
    @ApiResponse(responseCode = "422", description = "字典类型不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public DictTypeVO update(
      @Parameter(description = "字典类型主键", required = true, example = "1001")
          @PathVariable("dict-type-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "字典类型更新数据；name、code 与 isTree 必填",
              required = true)
          @RequestBody
          DictTypeDTO dto) {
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
  @Operation(
      summary = "删除字典类型",
      description =
          "按字典类型主键删除字典类型。字典类型不存在时不做处理，仍返回 204 且响应体为空；"
              + "若数据被标记为保留（reserved=yes），实体删除前回调会抛出 ErrorCodeException（422），删除不会执行。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "数据已标记为保留，禁止删除（RESERVED_DATA_CAN_NOT_REMOVE）")
  })
  public void delete(
      @Parameter(description = "字典类型主键", required = true, example = "1001")
          @PathVariable("dict-type-id")
          String id) {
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
  @Operation(
      summary = "按主键查询字典类型",
      description = "按字典类型主键查询字典类型并转换为字典类型视图；字典类型不存在时抛出 ErrorCodeException，返回 422。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回字典类型视图"),
    @ApiResponse(responseCode = "422", description = "字典类型不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public DictTypeVO getById(
      @Parameter(description = "字典类型主键", required = true, example = "1001")
          @PathVariable("dict-type-id")
          String id) {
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
  @Operation(
      summary = "分页查询字典类型",
      description =
          "分页查询字典类型。DictTypeQuery 支持 allRoot（yes 时仅匹配 parent 为空的根数据）、parentId 精确、"
              + "name 模糊、code 模糊、description 模糊、enabled 精确，空白字符串条件不生效，多个条件以 AND 组合；"
              + "分页与排序由 Pageable 提供（page 从 0 开始、size 每页大小、sort 排序）。"
              + "返回 PagedModel 包装的字典类型分页结果。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回字典类型分页结果")})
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
  @Operation(
      summary = "查询根字典类型列表",
      description =
          "查询根字典类型列表。方法会覆盖请求中的 allRoot 并将其设置为 yes，"
              + "再按 query 的其余条件调用 findAll，因此只返回 parent 为空的根字典类型；"
              + "结果最多返回 BaseQuery 默认上限 4000 条、未显式排序。返回 DictTypeVO 列表（非树形结构）。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回根字典类型视图列表")})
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
  @Operation(
      summary = "查询字典类型的直接子类型",
      description =
          "查询指定字典类型的直接子类型列表。方法会将 query 的 parentId 覆盖为路径中的字典类型主键、allRoot 设为 no；"
              + "allRoot=no 时不会追加根节点条件，实际按 parentId 精确过滤并叠加 query 中的其他条件。"
              + "不校验父字典类型是否存在，不存在时返回空列表；结果最多 4000 条、未显式排序，返回 DictTypeVO 列表。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回子字典类型视图列表")})
  public List<DictTypeVO> getChildren(
      @Parameter(description = "父字典类型主键", required = true, example = "1001")
          @PathVariable("dict-type-id")
          String id,
      DictTypeQuery query) {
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
  @Operation(
      summary = "树形查询字典类型",
      description =
          "以树形结构查询字典类型。先按 query 条件调用 findAll（allRoot=yes 时仅根节点，其余条件同 DictTypeQuery，"
              + "最多 4000 条），再用 TreeUtil 按 parentId 组装树（rootId 为 null）。"
              + "树节点包含 id、parentId、name，ordered 非空时作为 weight，子节点挂在 children 下；"
              + "通过 putExtra 写入的 isTree、code、fullName、description、label（名称）和 value（编码）与基本字段同级输出。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回字典类型树形节点列表")})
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
  @Operation(
      summary = "按字典类型主键查询字典数据",
      description =
          "按字典类型主键查询其全部字典数据。不校验字典类型是否存在，不存在或没有数据时返回空列表；"
              + "结果按 dictTypeId 缓存（缓存名 basic-dict-data），未显式排序。"
              + "返回 DictDataVO 列表（已填充 label、value、disabled，未填充 dictType 关联）。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回字典数据视图列表")})
  public List<DictDataVO> getDictDataById(
      @Parameter(description = "字典类型主键", required = true, example = "1001")
          @PathVariable("dict-type-id")
          String id) {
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
  @Operation(
      summary = "按字典类型编码查询字典数据",
      description =
          "按字典类型编码查询其全部字典数据。先按编码查询字典类型，编码不存在时抛出 ErrorCodeException（422）；"
              + "找到后按其主键查询字典数据（复用按主键查询逻辑，结果按类型主键缓存）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回字典数据视图列表"),
    @ApiResponse(responseCode = "422", description = "字典类型编码不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public List<DictDataVO> getDictDataByCode(
      @Parameter(description = "字典类型编码", required = true, example = "gender")
          @PathVariable("dict-type-code")
          String code) {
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
  @Operation(
      summary = "按字典类型主键查询树形字典数据",
      description =
          "按字典类型主键查询树形字典数据。先查询该类型下全部字典数据（不校验类型是否存在，不存在时为空列表），"
              + "再用 TreeUtil 按 parentId 组装树（rootId 为 null）。"
              + "树节点包含 id、parentId、name，ordered 非空时作为 weight，子节点挂在 children 下；"
              + "通过 putExtra 写入的 label、value、fullName、disabled、code、description、dictTypeId、jsonData、dictType 与基本字段同级输出。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回字典数据树形节点列表")})
  public List<Tree<String>> getDictDataTreeById(
      @Parameter(description = "字典类型主键", required = true, example = "1001")
          @PathVariable("dict-type-id")
          String id) {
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
  @Operation(
      summary = "按字典类型编码查询树形字典数据",
      description =
          "按字典类型编码查询树形字典数据。先按编码查询字典类型，编码不存在时抛出 ErrorCodeException（422）；"
              + "找到后查询其字典数据并按 parentId 组装树（rootId 为 null），树节点结构与按主键查询树形字典数据一致"
              + "（id、parentId、name、weight、children 及 putExtra 写入的 label、value、fullName、disabled、code、"
              + "description、dictTypeId、jsonData、dictType）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回字典数据树形节点列表"),
    @ApiResponse(responseCode = "422", description = "字典类型编码不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public List<Tree<String>> getDictDataTreeByCode(
      @Parameter(description = "字典类型编码", required = true, example = "gender")
          @PathVariable("dict-type-code")
          String code) {
    List<DictDataVO> vos = getDictDataByCode(code);
    return DictDataVO.toTree(vos);
  }

  /**
   * 查询全部字典类型及其字典数据，并按字典类型编码建立映射。
   *
   * @return 字典类型编码到该类型下字典数据列表的映射
   */
  @GetMapping("/all-with-map")
  @Operation(
      summary = "查询全部字典类型及其字典数据映射",
      description =
          "查询全部字典类型及其字典数据，并建立字典类型编码到该类型下字典数据视图列表的映射。"
              + "底层 DictTypeRepository.findAllAndFetch 通过 EntityGraph 一次加载全部类型及各类型 dictDataList"
              + "（列表按实体映射的 ordered 升序）；返回 HashMap，键为类型编码，值为 DictDataVO 列表，键顺序不保证；"
              + "未分页、不施加 BaseQuery 的 4000 条上限。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回字典类型编码到字典数据视图列表的映射")})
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
  @Operation(summary = "获取字典数据版本号", description = "获取字典数据版本号。当前实现固定返回 0，不读取任何数据，无请求参数、校验或业务异常。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回版本号 0")})
  public Integer getVersion() {
    return 0;
  }
}
