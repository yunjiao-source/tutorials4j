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
import tutorials4j.feature.upms.entity.OrganizeEntity;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.feature.upms.model.OrganizeDTO;
import tutorials4j.feature.upms.model.OrganizeVO;
import tutorials4j.feature.upms.model.RoleVO;
import tutorials4j.feature.upms.service.OrganizeQuery;
import tutorials4j.feature.upms.service.OrganizeService;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 组织控制器，提供组织的增删改查、关联角色查询、子组织查询、根组织查询、树形查询与分页查询接口。
 *
 * @author Yun Jiao
 */
@RestController
@RequestMapping("/upms/organizes")
@RequiredArgsConstructor
public class OrganizeUpmsController {
  private final OrganizeService organizeService;

  /**
   * 创建组织。
   *
   * @param dto 组织传输对象
   * @return 创建后的组织视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 父组织不存在时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public OrganizeVO create(@Valid @RequestBody OrganizeDTO dto) {
    OrganizeEntity entity = organizeService.create(dto);
    return OrganizeVO.of(entity);
  }

  /**
   * 更新指定组织。
   *
   * @param id 组织主键
   * @param dto 组织传输对象
   * @return 更新后的组织视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 组织不存在时抛出
   */
  @PutMapping("{organize-id}")
  public OrganizeVO update(
      @PathVariable("organize-id") String id, @Valid @RequestBody OrganizeDTO dto) {
    OrganizeEntity entity = organizeService.update(id, dto);
    return OrganizeVO.of(entity);
  }

  /**
   * 删除指定组织。
   *
   * @param id 组织主键
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 存在下级组织时抛出
   */
  @DeleteMapping("{organize-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("organize-id") String id) {
    organizeService.delete(id);
  }

  /**
   * 按主键查询组织。
   *
   * @param id 组织主键
   * @return 组织视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 组织不存在时抛出
   */
  @GetMapping("{organize-id}")
  public OrganizeVO getById(@PathVariable("organize-id") String id) {
    OrganizeEntity entity = organizeService.fetchById(id);
    return OrganizeVO.of(entity);
  }

  /**
   * 分页查询组织，并补充上级组织信息。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 组织分页结果
   */
  @GetMapping("page")
  public PagedModel<OrganizeVO> getByPage(OrganizeQuery query, Pageable pageable) {
    Page<OrganizeEntity> entities = organizeService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(OrganizeVO::withParent));
  }

  /**
   * 查询指定组织关联的角色列表。
   *
   * @param id 组织主键
   * @return 角色视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 组织不存在时抛出
   */
  @GetMapping("{organize-id}/roles")
  public List<RoleVO> getRolesById(@PathVariable("organize-id") String id) {
    Set<RoleEntity> entities = organizeService.findRolesById(id);
    return RoleVO.of(entities);
  }

  /**
   * 查询指定组织的直接子组织列表。
   *
   * @param id 组织主键
   * @return 子组织视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 组织不存在时抛出
   */
  @GetMapping("{organize-id}/children")
  public List<OrganizeVO> getChildrenById(@PathVariable("organize-id") String id) {
    List<OrganizeEntity> entities = organizeService.findChildrenById(id);
    return OrganizeVO.of(entities);
  }

  /**
   * 查询根组织列表。
   *
   * @param query 查询条件，方法会将 allRoot 设置为 yes
   * @return 根组织视图列表
   */
  @GetMapping("root")
  public List<OrganizeVO> getRoot(OrganizeQuery query) {
    query.setAllRoot(YesNoEnum.yes);
    List<OrganizeEntity> entities = organizeService.findAll(query);
    return OrganizeVO.of(entities);
  }

  /**
   * 查询组织列表。
   *
   * @param query 查询条件
   * @return 组织视图列表
   */
  @GetMapping("list")
  public List<OrganizeVO> getList(OrganizeQuery query) {
    List<OrganizeEntity> entities = organizeService.findAll(query);
    return OrganizeVO.of(entities);
  }

  /**
   * 以树形结构查询组织。
   *
   * @param query 查询条件
   * @return 组织树节点列表
   */
  @GetMapping("tree")
  public List<Tree<String>> getTree(OrganizeQuery query) {
    List<OrganizeEntity> entities = organizeService.findAll(query);

    return OrganizeVO.toTree(OrganizeVO.of(entities));
  }
}
