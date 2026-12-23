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
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.feature.upms.model.RoleVO;
import tutorials4j.feature.upms.model.UserCreateDTO;
import tutorials4j.feature.upms.model.UserUpdateDTO;
import tutorials4j.feature.upms.model.UserVO;
import tutorials4j.feature.upms.service.UserQuery;
import tutorials4j.feature.upms.service.UserService;

/**
 * 用户控制器，提供用户的增删改查、角色关联维护、按用户名查询与分页查询接口。
 *
 * @author YunJiao Yang
 */
@RestController
@RequestMapping("/upms/users")
@RequiredArgsConstructor
public class UserUpmsController {
  private final UserService userService;

  /**
   * 创建用户。
   *
   * @param dto 用户创建参数
   * @return 创建后的用户视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserVO create(@Valid @RequestBody UserCreateDTO dto) {
    UserEntity entity = userService.create(dto);
    return UserVO.of(entity);
  }

  /**
   * 更新指定用户。
   *
   * @param id 用户主键
   * @param dto 用户更新参数
   * @return 更新后的用户视图
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 用户不存在时抛出
   */
  @PutMapping("{user-id}")
  public UserVO update(@PathVariable("user-id") String id, @Valid @RequestBody UserUpdateDTO dto) {
    UserEntity entity = userService.update(id, dto);
    return UserVO.of(entity);
  }

  /**
   * 为指定用户设置角色。
   *
   * @param id 用户主键
   * @param roles 角色编码集合
   * @return 更新后的用户视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 用户不存在时抛出
   */
  @PutMapping("{user-id}/roles")
  public UserVO addRoles(@PathVariable("user-id") String id, Set<String> roles) {
    UserEntity entity = userService.addRoles(id, roles);
    return UserVO.of(entity);
  }

  /**
   * 删除指定用户。
   *
   * @param id 用户主键
   */
  @DeleteMapping("{user-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable("user-id") String id) {
    userService.delete(id);
  }

  /**
   * 按主键查询用户。
   *
   * @param id 用户主键
   * @return 用户视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 用户不存在时抛出
   */
  @GetMapping("{user-id}")
  public UserVO getById(@PathVariable("user-id") String id) {
    UserEntity entity = userService.fetchById(id);
    return UserVO.of(entity);
  }

  /**
   * 按用户名查询用户。
   *
   * @param username 用户名
   * @return 用户视图
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 用户不存在时抛出
   */
  @GetMapping("by-username/{username}")
  public UserVO getByUsername(@PathVariable("username") String username) {
    UserEntity entity = userService.findByUsername(username);
    return UserVO.of(entity);
  }

  /**
   * 查询指定用户关联的角色列表。
   *
   * @param id 用户主键
   * @return 角色视图列表
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 用户不存在时抛出
   */
  @GetMapping("{user-id}/roles")
  public List<RoleVO> getRolesById(@PathVariable("user-id") String id) {
    UserEntity entity = userService.fetchById(id);
    return RoleVO.of(entity.getRoles());
  }

  /**
   * 分页查询用户，并补充所属组织信息。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 用户分页结果
   */
  @GetMapping("page")
  public PagedModel<UserVO> getByPage(UserQuery query, Pageable pageable) {
    Page<UserEntity> entities = userService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(UserVO::withOrganize));
  }
}
