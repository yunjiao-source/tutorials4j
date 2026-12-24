package tutorials4j.feature.basic.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "基础功能-字典数据", description = "字典数据基础接口：提供字典数据的创建、更新、删除、按主键查询及分页查询。")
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
  @Operation(
      summary = "创建字典数据",
      description =
          "创建字典数据。请求体为 DictDataDTO，name、code、dictTypeId 必填（校验失败返回 400）；"
              + "parentId 非空时服务会按该主键查询父字典数据，父节点不存在时抛出 ErrorCodeException（422），"
              + "存在时建立父子关联；fullName 由实体持久化回调按父级完整名称拼接（无父级时为 name），"
              + "reserved、enabled 不在请求体中，由实体持久化回调分别默认为 no、yes。"
              + "保存成功后返回字典数据视图（自动填充 label、value、disabled 等派生字段），HTTP 状态码为 201。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回创建后的字典数据视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（name、code 或 dictTypeId 为空）"),
    @ApiResponse(responseCode = "422", description = "父字典数据不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public DictDataVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "字典数据创建数据；name、code 与 dictTypeId 必填",
              required = true)
          @RequestBody
          DictDataDTO dto) {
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
  @Operation(
      summary = "更新字典数据",
      description =
          "按字典数据主键更新字典数据。请求体为 DictDataDTO，name、code、dictTypeId 必填（校验失败返回 400）；"
              + "先按主键查询字典数据，不存在时抛出 ErrorCodeException（422）；"
              + "存在时将请求体属性复制到实体并保存，返回更新后的字典数据视图；"
              + "实体 preUpdate 回调会按当前父级重新计算 fullName。"
              + "与创建不同，更新逻辑不会根据 parentId 重新查询并绑定父节点。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的字典数据视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（name、code 或 dictTypeId 为空）"),
    @ApiResponse(responseCode = "422", description = "字典数据不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public DictDataVO update(
      @Parameter(description = "字典数据主键", required = true, example = "1001")
          @PathVariable("dict-data-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "字典数据更新数据；name、code 与 dictTypeId 必填",
              required = true)
          @RequestBody
          DictDataDTO dto) {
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
  @Operation(
      summary = "删除字典数据",
      description =
          "按字典数据主键删除字典数据。字典数据不存在时不做处理，仍返回 204 且响应体为空；"
              + "若数据被标记为保留（reserved=yes），实体删除前回调会抛出 ErrorCodeException（422），删除不会执行。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "数据已标记为保留，禁止删除（RESERVED_DATA_CAN_NOT_REMOVE）")
  })
  public void delete(
      @Parameter(description = "字典数据主键", required = true, example = "1001")
          @PathVariable("dict-data-id")
          String id) {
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
  @Operation(
      summary = "按主键查询字典数据",
      description = "按字典数据主键查询字典数据并转换为字典数据视图；字典数据不存在时抛出 ErrorCodeException，返回 422。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回字典数据视图"),
    @ApiResponse(responseCode = "422", description = "字典数据不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public DictDataVO getById(
      @Parameter(description = "字典数据主键", required = true, example = "1001")
          @PathVariable("dict-data-id")
          String id) {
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
  @Operation(
      summary = "分页查询字典数据",
      description =
          "分页查询字典数据。DictDataQuery 支持 allRoot（yes 时仅匹配 parent 为空的根数据）、parentId 精确、"
              + "name 模糊、code 精确、description 模糊、enabled 精确、dictTypeId 精确，空白字符串条件不生效，"
              + "多个条件以 AND 组合；分页与排序由 Pageable 提供（page 从 0 开始、size 每页大小、sort 排序）。"
              + "每条记录通过 DictDataVO.withDictType 转换，会一并填充所属字典类型 dictType 并生成派生字段；"
              + "返回 PagedModel 包装的字典数据分页结果。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回字典数据分页结果")})
  public PagedModel<DictDataVO> getByPage(DictDataQuery query, Pageable pageable) {
    Page<DictDataEntity> entities = dictDataService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(DictDataVO::withDictType));
  }
}
