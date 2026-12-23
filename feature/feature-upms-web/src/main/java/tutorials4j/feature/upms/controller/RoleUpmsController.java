package tutorials4j.feature.upms.controller;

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
  public RoleVO create(@Valid @RequestBody RoleCreateDTO dto) {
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
  public RoleVO update(@PathVariable("role-id") String id, @Valid @RequestBody RoleUpdateDTO dto) {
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
  public RoleVO addPermissions(@PathVariable("role-id") String id, Set<String> permissionCodes) {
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
  public RoleVO addMenus(@PathVariable("role-id") String id, Set<String> menuIds) {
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
  public RoleVO addOrganizes(@PathVariable("role-id") String id, Set<String> organizeIds) {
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
  public void delete(@PathVariable("role-id") String id) {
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
  public RoleVO getById(@PathVariable("role-id") String id) {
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
  public List<PermissionVO> getPermissionsById(@PathVariable("role-id") String id) {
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
  public List<MenuVO> getMenusById(@PathVariable("role-id") String id) {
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
  public List<OrganizeVO> getOrganizesById(@PathVariable("role-id") String id) {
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
  public PagedModel<RoleVO> getByPage(RoleQuery query, Pageable pageable) {
    Page<RoleEntity> entities = roleService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(RoleVO::of));
  }
}
