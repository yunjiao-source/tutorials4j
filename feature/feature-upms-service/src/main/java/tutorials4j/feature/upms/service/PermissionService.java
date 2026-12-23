package tutorials4j.feature.upms.service;

import jakarta.validation.Valid;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.upms.entity.PermissionEntity;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.model.PermissionCreateDTO;
import tutorials4j.feature.upms.model.PermissionUpdateDTO;
import tutorials4j.feature.upms.repository.PermissionRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 权限业务服务，负责权限的创建、更新、删除、查询以及权限关联角色查询。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class PermissionService implements BaseService<PermissionEntity, String> {
  private final PermissionRepository permissionRepository;

  /**
   * 获取权限仓储。
   *
   * @return 权限仓储
   */
  @Override
  public BaseRepository<PermissionEntity, String> getRepository() {
    return permissionRepository;
  }

  /**
   * 查询权限关联的角色集合。
   *
   * @param parentId 权限主键
   * @return 角色集合
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当权限不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public Set<RoleEntity> findRolesById(String parentId) {
    PermissionEntity entity = fetchById(parentId);
    return entity.getRoles();
  }

  /**
   * 创建权限。
   *
   * @param dto 权限创建信息
   * @return 保存后的权限实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   */
  public PermissionEntity create(@Valid PermissionCreateDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    PermissionEntity entity = new PermissionEntity();
    BeanUtils.copyProperties(dto, entity);

    return permissionRepository.save(entity);
  }

  /**
   * 更新权限信息。
   *
   * @param id 权限主键
   * @param dto 权限更新信息
   * @return 更新后的权限实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当权限不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public PermissionEntity update(String id, @Valid PermissionUpdateDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    PermissionEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return permissionRepository.save(entity);
  }

  /**
   * 删除指定权限，权限不存在时忽略。
   *
   * @param id 权限主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    permissionRepository.findById(id).ifPresent(permissionRepository::delete);
  }
}
