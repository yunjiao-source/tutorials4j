package tutorials4j.feature.upms.service;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.model.MenuDTO;
import tutorials4j.feature.upms.repository.MenuRepository;
import tutorials4j.feature.upms.repository.RoleRepository;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseRepository;
import tutorials4j.toolkit.data.hibernate.domain.BaseService;

/**
 * 菜单业务服务，负责菜单的增删改查以及路由菜单、启用菜单查询。
 *
 * @author YunJiao Yang
 */
@Getter
@Service
@Validated
@RequiredArgsConstructor
public class MenuService implements BaseService<MenuEntity, String> {
  private final MenuRepository menuRepository;
  private final RoleRepository roleRepository;

  /**
   * 获取菜单仓储。
   *
   * @return 菜单仓储
   */
  @Override
  public BaseRepository<MenuEntity, String> getRepository() {
    return menuRepository;
  }

  /**
   * 查询菜单关联的角色集合。
   *
   * @param parentId 菜单主键
   * @return 角色集合
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当菜单不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public Set<RoleEntity> findRolesById(String parentId) {
    MenuEntity entity = fetchById(parentId);
    return entity.getRoles();
  }

  /**
   * 查询指定菜单的子菜单列表。
   *
   * @param parentId 菜单主键
   * @return 子菜单列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当菜单不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public List<MenuEntity> findChildrenById(String parentId) {
    MenuEntity entity = fetchById(parentId);
    return entity.getChildren();
  }

  /**
   * 创建菜单，指定父菜单时建立父子关系。
   *
   * @param dto 菜单信息
   * @return 保存后的菜单实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当父菜单不存在时抛出
   */
  public MenuEntity create(@Valid MenuDTO dto) {
    Assert.notNull(dto, "dto must not be null");
    MenuEntity entity = new MenuEntity();
    BeanUtils.copyProperties(dto, entity);
    if (StringUtils.isNotBlank(dto.getParentId())) {
      MenuEntity parentEntity = this.fetchById(dto.getParentId());
      entity.setParent(parentEntity);
    }
    return menuRepository.save(entity);
  }

  /**
   * 更新菜单信息。
   *
   * @param id 菜单主键
   * @param dto 菜单信息
   * @return 更新后的菜单实体
   * @throws IllegalArgumentException 当 dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 当菜单不存在时抛出
   */
  @Transactional(rollbackFor = Exception.class)
  public MenuEntity update(String id, @Valid MenuDTO dto) {
    Assert.notNull(dto, "dto must not be null");

    MenuEntity entity = fetchById(id);
    BeanUtils.copyProperties(dto, entity);
    return menuRepository.save(entity);
  }

  /**
   * 删除指定菜单，菜单不存在时忽略。
   *
   * @param id 菜单主键
   */
  @Transactional(rollbackFor = Exception.class)
  public void delete(String id) {
    menuRepository.findById(id).ifPresent(menuRepository::delete);
  }

  /**
   * 查询前端路由菜单，即启用且非按钮类型的菜单。
   *
   * @return 路由菜单列表
   */
  public List<MenuEntity> findRouter() {
    MenuQuery query =
        MenuQuery.builder().typesNotIn(Set.of(MenuType.button)).enabled(YesNoEnum.yes).build();
    return findAll(query);
  }

  /**
   * 查询所有启用的菜单。
   *
   * @return 启用菜单列表
   */
  public List<MenuEntity> findAllValid() {
    MenuQuery query = MenuQuery.builder().enabled(YesNoEnum.yes).build();
    return findAll(query);
  }
}
