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
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.model.MenuVO;
import tutorials4j.feature.upms.model.OrganizeVO;
import tutorials4j.feature.upms.model.PermissionVO;
import tutorials4j.feature.upms.model.RoleCreateDTO;
import tutorials4j.feature.upms.model.RoleUpdateDTO;
import tutorials4j.feature.upms.model.RoleVO;
import tutorials4j.feature.upms.service.RoleQuery;
import tutorials4j.feature.upms.service.RoleService;

/**
 * 角色控制器，提供角色的增删改查、权限、菜单与组织关联维护及分页查询接口。
 *
 * @author YunJiao Yang
 */
@RestController
@RequestMapping("/upms/roles")
@RequiredArgsConstructor
@Tag(name = "UPMS-角色管理", description = "角色的创建、更新、删除与查询，角色权限、菜单、组织关联维护及分页查询接口。")
public class RoleUpmsController {
  private final RoleService roleService;

  /**
   * 创建角色。
   *
   * @param dto 角色创建参数
   * @return 创建后的角色视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "创建角色",
      description =
          "创建角色。请求体字段见 RoleCreateDTO：code、name 必填；description 可选；enabled 未指定时由实体持久化前回调默认填充"
              + " yes；reserved 不在创建参数中，由实体默认填充 no；DTO 中的 status 在 RoleEntity 中没有对应字段，复制时被忽略。"
              + "返回保存后的 RoleVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回角色视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（如 code、name 为空）")
  })
  public RoleVO create(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description =
                  "角色创建参数：code、name 必填；description、enabled 可选（enabled 未指定时持久化默认 yes）；"
                      + "status 当前没有对应实体字段，不会保存。",
              required = true)
          @Valid
          @RequestBody
          RoleCreateDTO dto) {
    RoleEntity entity = roleService.create(dto);
    return RoleVO.of(entity);
  }

  /**
   * 更新指定角色。
   *
   * @param id 角色主键
   * @param dto 角色更新参数
   * @return 更新后的角色视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @PutMapping("{role-id}")
  @Operation(
      summary = "更新角色",
      description =
          "按路径中的 role-id 查询角色，不存在时抛出错误码异常（422）；存在时把 RoleUpdateDTO 的所有字段整体复制到实体"
              + "（BeanUtils.copyProperties，未提供的可选字段会被置为 null）并保存，其中 name 必填；DTO 中的 status 在"
              + " RoleEntity 中没有对应字段，复制时被忽略。返回更新后的 RoleVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回角色视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（如 name 为空）"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public RoleVO update(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description =
                  "角色更新参数：name 必填；description、enabled 可选；未提供的可选字段在整体复制时会被置为 null；"
                      + "status 当前没有对应实体字段，不会保存。",
              required = true)
          @Valid
          @RequestBody
          RoleUpdateDTO dto) {
    RoleEntity entity = roleService.update(id, dto);
    return RoleVO.of(entity);
  }

  /**
   * 为指定角色设置权限。
   *
   * @param id 角色主键
   * @param permissionCodes 权限编码集合
   * @return 更新后的角色视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @PutMapping("{role-id}/permissions")
  @Operation(
      summary = "为角色设置权限",
      description =
          "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时使用服务按权限编码集合查询到的权限覆盖该角色原有的"
              + "全部权限。查询只返回实际存在的权限，未匹配到权限的编码会被忽略且不报错；若没有任何编码匹配到权限，"
              + "则该角色的权限关联会被清空。返回更新后的 RoleVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "设置成功，返回角色视图"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public RoleVO addPermissions(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id,
      @Parameter(
              description =
                  "权限编码集合；方法未标注 @RequestParam，Spring 将其作为同名请求参数（查询参数或表单参数）绑定为"
                      + " Set<String>，请使用单个 permissionCodes 参数并以逗号分隔多个编码，例如"
                      + " permissionCodes=system:user:read,system:user:write；不能通过 JSON 请求体传递",
              required = true,
              example = "system:user:read,system:user:write")
          Set<String> permissionCodes) {
    RoleEntity entity = roleService.addPermissions(id, permissionCodes);
    return RoleVO.of(entity);
  }

  /**
   * 为指定角色设置菜单。
   *
   * @param id 角色主键
   * @param menuIds 菜单主键集合
   * @return 更新后的角色视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @PutMapping("{role-id}/menus")
  @Operation(
      summary = "为角色设置菜单",
      description =
          "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时使用服务按菜单主键集合查询到的菜单覆盖该角色原有的"
              + "全部菜单。查询只返回实际存在的菜单，未匹配到菜单的主键会被忽略且不报错；若没有任何主键匹配到菜单，"
              + "则该角色的菜单关联会被清空。返回更新后的 RoleVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "设置成功，返回角色视图"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public RoleVO addMenus(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id,
      @Parameter(
              description =
                  "菜单主键集合；方法未标注 @RequestParam，Spring 将其作为同名请求参数（查询参数或表单参数）绑定为"
                      + " Set<String>，请使用单个 menuIds 参数并以逗号分隔多个主键，例如 menuIds=10000,1000201；"
                      + "不能通过 JSON 请求体传递",
              required = true,
              example = "10000,1000201")
          Set<String> menuIds) {
    RoleEntity entity = roleService.addMenus(id, menuIds);
    return RoleVO.of(entity);
  }

  /**
   * 为指定角色设置组织。
   *
   * @param id 角色主键
   * @param organizeIds 组织主键集合
   * @return 更新后的角色视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @PutMapping("{role-id}/organizes")
  @Operation(
      summary = "为角色设置组织",
      description =
          "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时使用服务按组织主键集合查询到的组织覆盖该角色原有的"
              + "全部组织。查询只返回实际存在的组织，未匹配到组织的主键会被忽略且不报错；若没有任何主键匹配到组织，"
              + "则该角色的组织关联会被清空。返回更新后的 RoleVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "设置成功，返回角色视图"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public RoleVO addOrganizes(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id,
      @Parameter(
              description =
                  "组织主键集合；方法未标注 @RequestParam，Spring 将其作为同名请求参数（查询参数或表单参数）绑定为"
                      + " Set<String>，请使用单个 organizeIds 参数并以逗号分隔多个主键，例如"
                      + " organizeIds=2113162438353489999,2113162438353490000；不能通过 JSON 请求体传递",
              required = true,
              example = "2113162438353489999,2113162438353490000")
          Set<String> organizeIds) {
    RoleEntity entity = roleService.addOrganizes(id, organizeIds);
    return RoleVO.of(entity);
  }

  /**
   * 删除指定角色。
   *
   * @param id 角色主键
   */
  @DeleteMapping("{role-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "删除角色",
      description =
          "按 role-id 查找角色并删除，角色不存在时直接忽略并成功返回。若角色被标记为数据保留（reserved=yes），"
              + "删除前的实体回调会拒绝删除并抛出错误码异常（422）。删除成功时返回 204，无响应体。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体", content = @Content),
    @ApiResponse(responseCode = "422", description = "角色被标记为保留，禁止删除（ErrorCodeException）")
  })
  public void delete(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id) {
    roleService.delete(id);
  }

  /**
   * 按主键查询角色。
   *
   * @param id 角色主键
   * @return 角色视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @GetMapping("{role-id}")
  @Operation(
      summary = "按主键查询角色",
      description = "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时返回 RoleVO（不包含权限、菜单与组织集合）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回角色视图"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public RoleVO getById(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id) {
    RoleEntity entity = roleService.fetchById(id);
    return RoleVO.of(entity);
  }

  /**
   * 查询指定角色关联的权限列表。
   *
   * @param id 角色主键
   * @return 权限视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @GetMapping("{role-id}/permissions")
  @Operation(
      summary = "查询角色关联的权限",
      description =
          "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时返回该角色当前关联的权限列表（PermissionVO 列表，" + "集合顺序不保证）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回权限视图列表"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public List<PermissionVO> getPermissionsById(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id) {
    RoleEntity entity = roleService.fetchById(id);
    return PermissionVO.of(entity.getPermissions());
  }

  /**
   * 查询指定角色关联的菜单列表。
   *
   * @param id 角色主键
   * @return 菜单视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @GetMapping("{role-id}/menus")
  @Operation(
      summary = "查询角色关联的菜单",
      description = "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时返回该角色当前关联的菜单列表（MenuVO 列表，" + "集合顺序不保证）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回菜单视图列表"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public List<MenuVO> getMenusById(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id) {
    RoleEntity entity = roleService.fetchById(id);
    return MenuVO.of(entity.getMenus());
  }

  /**
   * 查询指定角色关联的组织列表。
   *
   * @param id 角色主键
   * @return 组织视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 角色不存在时抛出
   */
  @GetMapping("{role-id}/organizes")
  @Operation(
      summary = "查询角色关联的组织",
      description =
          "按 role-id 查询角色，不存在时抛出错误码异常（422）；存在时返回该角色当前关联的组织列表（OrganizeVO 列表，" + "返回顺序不保证）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回组织视图列表"),
    @ApiResponse(responseCode = "422", description = "角色不存在（ErrorCodeException）")
  })
  public List<OrganizeVO> getOrganizesById(
      @Parameter(description = "角色主键", required = true, example = "2113161803281338368")
          @PathVariable("role-id")
          String id) {
    RoleEntity entity = roleService.fetchById(id);
    return OrganizeVO.of(entity.getOrganizes());
  }

  /**
   * 分页查询角色。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 角色分页结果
   */
  @GetMapping("page")
  @Operation(
      summary = "分页查询角色",
      description =
          "按 RoleQuery 条件分页查询角色，查询条件以 AND 组合、为空时不参与筛选：keyword 非空白时对编码、名称、描述做"
              + "模糊匹配（三者 OR）；code 做编码精确匹配；enabled、reserved 精确匹配；createdDateBegin、createdDateEnd 分别"
              + "匹配创建时间不早于、不晚于指定时间的角色。分页与排序由 Spring Data Pageable 处理（page 从 0 开始，支持"
              + " size、sort）；服务未显式设置默认排序。返回 PagedModel<RoleVO>，不包含权限、菜单与组织集合。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回角色分页结果"),
    @ApiResponse(responseCode = "400", description = "查询参数或分页参数绑定失败（如枚举、时间格式非法）")
  })
  public PagedModel<RoleVO> getByPage(RoleQuery query, Pageable pageable) {
    Page<RoleEntity> entities = roleService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(RoleVO::of));
  }
}
