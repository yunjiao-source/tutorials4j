package tutorials4j.feature.upms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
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
import tutorials4j.feature.upms.entity.PermissionEntity;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.model.PermissionCreateDTO;
import tutorials4j.feature.upms.model.PermissionUpdateDTO;
import tutorials4j.feature.upms.model.PermissionVO;
import tutorials4j.feature.upms.model.RoleVO;
import tutorials4j.feature.upms.service.PermissionQuery;
import tutorials4j.feature.upms.service.PermissionService;

/**
 * 权限控制器，提供权限的增删改查、关联角色查询与分页查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/upms/permissions")
@RequiredArgsConstructor
@Tag(name = "UPMS-权限管理", description = "权限的创建、更新、删除与查询，权限关联角色查询及分页查询接口。")
public class PermissionUpmsController {
  private final PermissionService permissionService;

  /**
   * 创建权限。
   *
   * @param dto 权限创建参数
   * @return 创建后的权限视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "创建权限",
      description =
          "创建权限。请求体字段见 PermissionCreateDTO：code、name 必填；description 可选；enabled 未指定时由实体持久化前"
              + "回调默认填充 yes；reserved 不在创建参数中，由实体默认填充 no。返回保存后的 PermissionVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回权限视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（如 code、name 为空）")
  })
  public PermissionVO create(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "权限创建参数：code、name 必填；description 可选；enabled 未指定时持久化默认 yes。",
              required = true)
          @Valid
          @RequestBody
          PermissionCreateDTO dto) {
    PermissionEntity entity = permissionService.create(dto);
    return PermissionVO.of(entity);
  }

  /**
   * 更新指定权限。
   *
   * @param id 权限主键
   * @param dto 权限更新参数
   * @return 更新后的权限视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 权限不存在时抛出
   */
  @PutMapping("{permission-id}")
  @Operation(
      summary = "更新权限",
      description =
          "按路径中的 permission-id 查询权限，不存在时抛出错误码异常（422）；存在时把 PermissionUpdateDTO 的所有字段整体"
              + "复制到实体（BeanUtils.copyProperties，未提供的可选字段会被置为 null）并保存，其中 name 必填。"
              + "返回更新后的 PermissionVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回权限视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（如 name 为空）"),
    @ApiResponse(responseCode = "422", description = "权限不存在（ErrorCodeException）")
  })
  public PermissionVO update(
      @Parameter(description = "权限主键", required = true, example = "2116003905971294208")
          @PathVariable("permission-id")
          String id,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "权限更新参数：name 必填；description 可选；未提供的可选字段在整体复制时会被置为 null。",
              required = true)
          @Valid
          @RequestBody
          PermissionUpdateDTO dto) {
    PermissionEntity entity = permissionService.update(id, dto);
    return PermissionVO.of(entity);
  }

  /**
   * 删除指定权限。
   *
   * @param id 权限主键
   */
  @DeleteMapping("{permission-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "删除权限",
      description =
          "按 permission-id 查找权限并删除，权限不存在时直接忽略并成功返回。若权限被标记为数据保留（reserved=yes），"
              + "删除前的实体回调会拒绝删除并抛出错误码异常（422）。删除成功时返回 204，无响应体。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体", content = @Content),
    @ApiResponse(responseCode = "422", description = "权限被标记为保留，禁止删除（ErrorCodeException）")
  })
  public void delete(
      @Parameter(description = "权限主键", required = true, example = "2116003905971294208")
          @PathVariable("permission-id")
          String id) {
    permissionService.delete(id);
  }

  /**
   * 按主键查询权限。
   *
   * @param id 权限主键
   * @return 权限视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 权限不存在时抛出
   */
  @GetMapping("{permission-id}")
  @Operation(
      summary = "按主键查询权限",
      description = "按 permission-id 查询权限，不存在时抛出错误码异常（422）；存在时返回 PermissionVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回权限视图"),
    @ApiResponse(responseCode = "422", description = "权限不存在（ErrorCodeException）")
  })
  public PermissionVO getById(
      @Parameter(description = "权限主键", required = true, example = "2116003905971294208")
          @PathVariable("permission-id")
          String id) {
    PermissionEntity entity = permissionService.fetchById(id);
    return PermissionVO.of(entity);
  }

  /**
   * 查询指定权限关联的角色列表。
   *
   * @param id 权限主键
   * @return 角色视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 权限不存在时抛出
   */
  @GetMapping("{permission-id}/roles")
  @Operation(
      summary = "查询权限关联的角色",
      description =
          "按 permission-id 查询权限，不存在时抛出错误码异常（422）；存在时返回该权限当前关联的角色列表（RoleVO 列表，" + "集合顺序不保证）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回角色视图列表"),
    @ApiResponse(responseCode = "422", description = "权限不存在（ErrorCodeException）")
  })
  public List<RoleVO> getRolesById(
      @Parameter(description = "权限主键", required = true, example = "2116003905971294208")
          @PathVariable("permission-id")
          String id) {
    Set<RoleEntity> entities = permissionService.findRolesById(id);
    return RoleVO.of(entities);
  }

  /**
   * 分页查询权限。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 权限分页结果
   */
  @GetMapping("page")
  @Operation(
      summary = "分页查询权限",
      description =
          "按 PermissionQuery 条件分页查询权限，查询条件以 AND 组合、为空时不参与筛选：keyword 非空白时对权限编码、名称、"
              + "描述做模糊匹配（三者 OR）；code 做编码精确匹配；name 对权限名称做模糊匹配；enabled、reserved 精确匹配。"
              + "PermissionQuery 的 description 字段当前未被 addSpec 使用，不会参与筛选。分页与排序由 Spring Data Pageable"
              + " 处理（page 从 0 开始，支持 size、sort）；服务未显式设置默认排序。返回 PagedModel<PermissionVO>。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回权限分页结果"),
    @ApiResponse(responseCode = "400", description = "查询参数或分页参数绑定失败（如枚举格式非法）")
  })
  public PagedModel<PermissionVO> getByPage(PermissionQuery query, Pageable pageable) {
    Page<PermissionEntity> entities = permissionService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(PermissionVO::of));
  }
}
