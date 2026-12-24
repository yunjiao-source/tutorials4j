package tutorials4j.feature.basic.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "基础功能-系统配置", description = "系统配置基础接口：提供配置的创建、更新、删除、按主键查询、按编码查询、按分类查询启用配置及分页查询。")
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
  @Operation(
      summary = "创建系统配置",
      description =
          "创建系统配置。请求体为 ConfigCreateDTO，name 与 code 必填（校验失败返回 400）；"
              + "reserved、enabled 未提供时由实体持久化回调分别默认为 no、yes。"
              + "保存成功后返回配置视图，HTTP 状态码为 201。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回创建后的配置视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（name 或 code 为空）")
  })
  public ConfigVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "配置创建数据；name 与 code 必填",
              required = true)
          @RequestBody
          ConfigCreateDTO dto) {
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
  @Operation(
      summary = "更新系统配置",
      description =
          "按配置主键更新系统配置。请求体为 ConfigUpdateDTO，name 必填（校验失败返回 400），"
              + "可更新 name、value、category、description、enabled，配置编码 code 不在更新对象中、不可通过本接口修改；"
              + "先按主键查询配置，不存在时抛出 ErrorCodeException（422）；"
              + "存在时将请求体属性复制到实体并保存，返回更新后的配置视图。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的配置视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（name 为空）"),
    @ApiResponse(responseCode = "422", description = "配置不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public ConfigVO update(
      @Parameter(description = "配置主键", required = true, example = "1001") @PathVariable("config-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "配置更新数据；name 必填",
              required = true)
          @RequestBody
          ConfigUpdateDTO dto) {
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
  @Operation(
      summary = "删除系统配置",
      description =
          "按配置主键删除系统配置。配置不存在时不做处理，仍返回 204 且响应体为空；"
              + "若配置数据被标记为保留（reserved=yes），实体删除前回调会抛出 ErrorCodeException（422），删除不会执行。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "数据已标记为保留，禁止删除（RESERVED_DATA_CAN_NOT_REMOVE）")
  })
  public void delete(
      @Parameter(description = "配置主键", required = true, example = "1001") @PathVariable("config-id")
          String id) {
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
  @Operation(
      summary = "按主键查询系统配置",
      description = "按配置主键查询系统配置并转换为配置视图；配置不存在时抛出 ErrorCodeException，返回 422。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回配置视图"),
    @ApiResponse(responseCode = "422", description = "配置不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public ConfigVO getById(
      @Parameter(description = "配置主键", required = true, example = "1001") @PathVariable("config-id")
          String id) {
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
  @Operation(
      summary = "按配置编码查询系统配置",
      description = "按配置编码查询系统配置（ConfigRepository.findByCode）。找到时返回配置视图；不存在时返回 null，不抛出异常。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回配置视图；不存在时返回 null")})
  public ConfigVO getByCode(
      @Parameter(description = "配置编码", required = true, example = "site.name")
          @PathVariable("config-code")
          String code) {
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
  @Operation(
      summary = "查询分类下已启用的系统配置",
      description =
          "查询指定分类下已启用的系统配置。服务以 category 与 enabled=yes 构建查询；"
              + "由于 ConfigSpecification.categoryEqual 实际使用 LIKE %category%，分类按模糊匹配，并同时要求 enabled=yes。"
              + "结果最多返回 BaseQuery 默认上限 4000 条、未显式排序，并按 category 缓存（缓存名 basic-config）。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回已启用的配置视图列表")})
  public List<ConfigVO> getValidByCategory(
      @Parameter(description = "配置分类", required = true, example = "site")
          @PathVariable("config-category")
          String category) {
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
  @Operation(
      summary = "分页查询系统配置",
      description =
          "分页查询系统配置。ConfigQuery 支持 name、key、category、description 四个模糊匹配条件"
              + "（按 %关键字% 匹配，空白条件不生效）以及 enabled 精确匹配，多个条件以 AND 组合；"
              + "分页与排序由 Pageable 提供（page 从 0 开始、size 每页大小、sort 排序）。"
              + "返回 PagedModel 包装的配置视图分页结果，包含 content 配置视图列表及 page 分页元数据。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回配置分页结果")})
  public PagedModel<ConfigVO> getByPage(ConfigQuery query, Pageable pageable) {
    Page<ConfigEntity> entities = configService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(ConfigVO::of));
  }
}
