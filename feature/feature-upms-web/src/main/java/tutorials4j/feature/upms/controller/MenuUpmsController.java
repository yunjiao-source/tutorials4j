package tutorials4j.feature.upms.controller;

import cn.hutool.core.lang.tree.Tree;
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
import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.model.MenuDTO;
import tutorials4j.feature.upms.model.MenuVO;
import tutorials4j.feature.upms.model.RoleVO;
import tutorials4j.feature.upms.service.MenuQuery;
import tutorials4j.feature.upms.service.MenuService;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 菜单控制器，提供菜单的增删改查、关联角色查询、子菜单查询、根菜单查询、路由查询、树形查询与分页查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/upms/menus")
@RequiredArgsConstructor
public class MenuUpmsController {
  private final MenuService menuService;

  /**
   * 创建菜单。
   *
   * @param dto 菜单传输对象
   * @return 创建后的菜单视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 父菜单不存在时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MenuVO create(@Valid @RequestBody MenuDTO dto) {
    MenuEntity entity = menuService.create(dto);
    return MenuVO.of(entity);
  }

  /**
   * 更新指定菜单。
   *
   * @param id 菜单主键
   * @param dto 菜单传输对象
   * @return 更新后的菜单视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 菜单不存在时抛出
   */
  @PutMapping("{menu-id}")
  public MenuVO update(@PathVariable("menu-id") String id, @Valid @RequestBody MenuDTO dto) {
    MenuEntity entity = menuService.update(id, dto);
    return MenuVO.of(entity);
  }

  /**
   * 删除指定菜单。
   *
   * @param id 菜单主键
   */
  @DeleteMapping("{menu-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("menu-id") String id) {
    menuService.delete(id);
  }

  /**
   * 按主键查询菜单。
   *
   * @param id 菜单主键
   * @return 菜单视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 菜单不存在时抛出
   */
  @GetMapping("{menu-id}")
  public MenuVO getById(@PathVariable("menu-id") String id) {
    MenuEntity entity = menuService.fetchById(id);
    return MenuVO.of(entity);
  }

  /**
   * 查询指定菜单关联的角色列表。
   *
   * @param id 菜单主键
   * @return 角色视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 菜单不存在时抛出
   */
  @GetMapping("{menu-id}/roles")
  public List<RoleVO> getRolesById(@PathVariable("menu-id") String id) {
    Set<RoleEntity> entities = menuService.findRolesById(id);
    return RoleVO.of(entities);
  }

  /**
   * 查询指定菜单的直接子菜单列表。
   *
   * @param id 菜单主键
   * @return 子菜单视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 菜单不存在时抛出
   */
  @GetMapping("{menu-id}/children")
  public List<MenuVO> getChildrenById(@PathVariable("menu-id") String id) {
    List<MenuEntity> entities = menuService.findChildrenById(id);
    return MenuVO.of(entities);
  }

  /**
   * 查询根菜单列表，排除按钮类型菜单。
   *
   * @param query 查询条件，方法会将 allRoot 设置为 yes 并排除按钮类型
   * @return 根菜单视图列表
   */
  @GetMapping("root")
  public List<MenuVO> getRoot(MenuQuery query) {
    query.setAllRoot(YesNoEnum.yes);
    query.setTypesNotIn(Set.of(MenuType.button));
    List<MenuEntity> entities = menuService.findAll(query);
    return MenuVO.of(entities);
  }

  /**
   * 查询路由菜单树，排除按钮类型菜单。
   *
   * @param query 查询条件，方法会排除按钮类型
   * @return 菜单路由树节点列表
   */
  @GetMapping("router")
  public List<Tree<String>> getRouter(MenuQuery query) {
    query.setTypesNotIn(Set.of(MenuType.button));
    List<MenuEntity> entities = menuService.findAll(query);

    return MenuVO.toTree(MenuVO.of(entities));
  }

  /**
   * 查询菜单列表。
   *
   * @param query 查询条件
   * @return 菜单视图列表
   */
  @GetMapping("list")
  public List<MenuVO> getList(MenuQuery query) {
    List<MenuEntity> entities = menuService.findAll(query);
    return MenuVO.of(entities);
  }

  /**
   * 统计菜单数量。
   *
   * @param query 查询条件
   * @return 符合条件的菜单数量
   */
  @GetMapping("count")
  public long getCount(MenuQuery query) {
    return menuService.count(query);
  }

  /**
   * 以树形结构查询菜单。
   *
   * @param query 查询条件
   * @return 菜单树节点列表
   */
  @GetMapping("tree")
  public List<Tree<String>> getTree(MenuQuery query) {
    List<MenuEntity> entities = menuService.findAll(query);
    return MenuVO.toTree(MenuVO.of(entities));
  }

  /**
   * 分页查询菜单。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 菜单分页结果
   */
  @GetMapping("page")
  public PagedModel<MenuVO> getByPage(MenuQuery query, Pageable pageable) {
    Page<MenuEntity> entities = menuService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(MenuVO::of));
  }
}
