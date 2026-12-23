package tutorials4j.feature.upms.service;

import jakarta.validation.Valid;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.feature.upms.entity.OrganizeEntity;
import tutorials4j.feature.upms.entity.PermissionEntity;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.exception.UpmsFeatureErrorCode;
import tutorials4j.feature.upms.model.RoleCreateDTO;
import tutorials4j.feature.upms.model.RoleUpdateDTO;
import tutorials4j.feature.upms.repository.MenuRepository;
import tutorials4j.feature.upms.repository.OrganizeRepository;
import tutorials4j.feature.upms.repository.PermissionRepository;
import tutorials4j.feature.upms.repository.RoleRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 角色业务服务，负责角色的创建、更新、删除、查询，以及角色关联的权限、菜单和组织维护。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class RoleService implements BaseService<RoleEntity, String> {
  private final RoleRepository roleRepository;
  private final PermissionRepository permissionRepository;
  private final MenuRepository menuRepository;
  private final OrganizeRepository organizeRepository;

  /**
   * 获取角色仓储。
   *
   * @return 角色仓储
   */
  @Override
  public BaseRepository<RoleEntity, String> getRepository() {
    return roleRepository;
  }

  /**
   * 创建角色。
   *
   * @param dto 角色创建信息
   * @return 保存后的角色实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   */
  public RoleEntity create(@Valid RoleCreateDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    RoleEntity entity = new RoleEntity();
    BeanUtils.copyProperties(dto, entity);

    return roleRepository.save(entity);
  }

  /**
   * 更新角色信息。
   *
   * @param id 角色主键
   * @param dto 角色更新信息
   * @return 更新后的角色实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当角色不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public RoleEntity update(String id, @Valid RoleUpdateDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    RoleEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return roleRepository.save(entity);
  }

  /**
   * 删除指定角色，角色不存在时忽略。
   *
   * @param id 角色主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    roleRepository.findById(id).ifPresent(roleRepository::delete);
  }

  /**
   * 为角色覆盖设置权限集合。
   *
   * @param id 角色主键
   * @param permissions 权限编码集合
   * @return 更新后的角色实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当角色不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public RoleEntity addPermissions(String id, Collection<String> permissions) {
    RoleEntity roleEntity = fetchById(id);

    Set<PermissionEntity> entities = permissionRepository.findByCodeIn(permissions);
    roleEntity.setPermissions(entities);
    return roleRepository.save(roleEntity);
  }

  /**
   * 为角色覆盖设置菜单集合。
   *
   * @param id 角色主键
   * @param menus 菜单主键集合
   * @return 更新后的角色实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当角色不存在时抛出
   */
  public RoleEntity addMenus(String id, Set<String> menus) {
    RoleEntity roleEntity = fetchById(id);

    List<MenuEntity> entities = menuRepository.findAllById(menus);
    roleEntity.setMenus(new HashSet<>(entities));
    return roleRepository.save(roleEntity);
  }

  /**
   * 为角色覆盖设置组织集合。
   *
   * @param id 角色主键
   * @param organizes 组织主键集合
   * @return 更新后的角色实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当角色不存在时抛出
   */
  public RoleEntity addOrganizes(String id, Set<String> organizes) {
    RoleEntity roleEntity = fetchById(id);

    List<OrganizeEntity> entities = organizeRepository.findAllById(organizes);
    roleEntity.setOrganizes(entities);
    return roleRepository.save(roleEntity);
  }

  /**
   * 根据角色编码查询角色。
   *
   * @param code 角色编码
   * @return 角色实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当角色不存在时抛出
   */
  public RoleEntity findByCode(String code) {
    Assert.hasText("code", "code must not be null or empty");
    return roleRepository
        .findByCode(code)
        .orElseThrow(() -> UpmsFeatureErrorCode.ROLE_NOT_FOUND.throwed().param("code", code));
  }
}
