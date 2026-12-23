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
  public PermissionVO create(@Valid @RequestBody PermissionCreateDTO dto) {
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
  public PermissionVO update(
      @PathVariable("permission-id") String id, @Valid @RequestBody PermissionUpdateDTO dto) {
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
  public void delete(@PathVariable("permission-id") String id) {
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
  public PermissionVO getById(@PathVariable("permission-id") String id) {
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
  public List<RoleVO> getRolesById(@PathVariable("permission-id") String id) {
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
  public PagedModel<PermissionVO> getByPage(PermissionQuery query, Pageable pageable) {
    Page<PermissionEntity> entities = permissionService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(PermissionVO::of));
  }
}
