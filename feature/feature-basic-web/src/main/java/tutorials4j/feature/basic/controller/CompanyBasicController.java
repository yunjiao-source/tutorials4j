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
import tutorials4j.feature.basic.entity.CompanyEntity;
import tutorials4j.feature.basic.model.CompanyDTO;
import tutorials4j.feature.basic.model.CompanyVO;
import tutorials4j.feature.basic.service.CompanyQuery;
import tutorials4j.feature.basic.service.CompanyService;

/**
 * 公司基础接口控制器，提供公司的增删改查、分页查询和按组织编码查询接口。
 *
 * @author Yun Jiao
 */
@Tag(name = "基础功能-公司管理", description = "公司基础接口：提供公司的创建、更新、删除、按主键查询、按组织编码查询及分页查询。")
@RestController
@RequestMapping("/basic/companies")
@RequiredArgsConstructor
public class CompanyBasicController {
  private final CompanyService companyService;

  /**
   * 创建公司。
   *
   * @param dto 公司传输对象
   * @return 创建后的公司视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "创建公司",
      description =
          "创建公司。请求体为 CompanyDTO，organizeCode 与 name 必填（校验失败返回 400）；"
              + "reserved、enabled 未提供时由实体持久化回调分别默认为 no、yes。"
              + "保存成功后返回创建后的公司视图，HTTP 状态码为 201。organizeCode 在数据库中存在唯一约束，同一编码不能重复。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回创建后的公司视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（organizeCode 或 name 为空）")
  })
  public CompanyVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "公司创建数据；organizeCode 与 name 必填",
              required = true)
          @RequestBody
          CompanyDTO dto) {
    CompanyEntity entity = companyService.create(dto);
    return CompanyVO.of(entity);
  }

  /**
   * 更新指定公司。
   *
   * @param id 公司主键
   * @param dto 公司传输对象
   * @return 更新后的公司视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 公司不存在时抛出
   */
  @PutMapping("{company-id}")
  @Operation(
      summary = "更新公司",
      description =
          "按公司主键更新公司。请求体为 CompanyDTO，organizeCode 与 name 必填（校验失败返回 400）；"
              + "先按主键查询公司，不存在时抛出 ErrorCodeException（422）；"
              + "存在时将请求体属性复制到实体并保存，返回更新后的公司视图，HTTP 状态码为 200。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的公司视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（organizeCode 或 name 为空）"),
    @ApiResponse(responseCode = "422", description = "公司不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public CompanyVO update(
      @Parameter(description = "公司主键", required = true, example = "1001")
          @PathVariable("company-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "公司更新数据；organizeCode 与 name 必填",
              required = true)
          @RequestBody
          CompanyDTO dto) {
    CompanyEntity entity = companyService.update(id, dto);
    return CompanyVO.of(entity);
  }

  /**
   * 删除指定公司。
   *
   * @param id 公司主键
   */
  @DeleteMapping("{company-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "删除公司",
      description =
          "按公司主键删除公司。公司不存在时不做处理，仍返回 204 且响应体为空；"
              + "若公司数据被标记为保留（reserved=yes），实体删除前回调会抛出 ErrorCodeException（422），删除不会执行。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "数据已标记为保留，禁止删除（RESERVED_DATA_CAN_NOT_REMOVE）")
  })
  public void delete(
      @Parameter(description = "公司主键", required = true, example = "1001")
          @PathVariable("company-id")
          String id) {
    companyService.delete(id);
  }

  /**
   * 按主键查询公司。
   *
   * @param id 公司主键
   * @return 公司视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 公司不存在时抛出
   */
  @GetMapping("{company-id}")
  @Operation(
      summary = "按主键查询公司",
      description = "按公司主键查询公司并转换为公司视图；公司不存在时抛出 ErrorCodeException，返回 422。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回公司视图"),
    @ApiResponse(responseCode = "422", description = "公司不存在（FIND_ENTITY_NOT_EXISTS）")
  })
  public CompanyVO getById(
      @Parameter(description = "公司主键", required = true, example = "1001")
          @PathVariable("company-id")
          String id) {
    CompanyEntity entity = companyService.fetchById(id);
    return CompanyVO.of(entity);
  }

  /**
   * 分页查询公司。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 公司分页结果
   */
  @GetMapping("page")
  @Operation(
      summary = "分页查询公司",
      description =
          "分页查询公司。CompanyQuery 支持 name、shortName、companyType 三个模糊匹配条件"
              + "（按 %关键字% 匹配，空白条件不生效），多个条件以 AND 组合；"
              + "分页与排序由 Pageable 提供（page 从 0 开始、size 每页大小、sort 排序）。"
              + "返回 PagedModel 包装的公司视图分页结果，包含 content 公司视图列表及 page 分页元数据。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回公司分页结果")})
  public PagedModel<CompanyVO> getByPage(CompanyQuery query, Pageable pageable) {
    Page<CompanyEntity> entities = companyService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(CompanyVO::of));
  }

  /**
   * 按组织编码查询公司。
   *
   * @param organizeCode 组织编码
   * @return 公司视图，不存在时返回 null
   */
  @GetMapping("/by-organize-code/{organize-code}")
  @Operation(
      summary = "按组织编码查询公司",
      description =
          "按组织编码查询公司，查询结果按 organizeCode 缓存（缓存名 basic-company）。" + "找到时返回公司视图；不存在时返回 null（不抛出异常）。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回公司视图；不存在时返回 null")})
  public CompanyVO getByOrganizeId(
      @Parameter(description = "组织编码", required = true, example = "ORG-10001")
          @PathVariable("organize-code")
          String organizeCode) {
    return companyService
        .getCompanyRepository()
        .findByOrganizeCode(organizeCode)
        .map(CompanyVO::of)
        .orElse(null);
  }
}
