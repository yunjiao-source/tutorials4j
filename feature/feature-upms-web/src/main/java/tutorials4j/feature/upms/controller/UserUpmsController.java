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
@Tag(name = "UPMS-用户管理", description = "用户账户的创建、更新、删除与查询，用户角色关联维护，以及按用户名和分页查询接口。")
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
  @Operation(
      summary = "创建用户",
      description =
          "创建用户账号。请求体字段见 UserCreateDTO：username 必填；password 为空时由服务随机生成 6 位字母密码后加密保存，"
              + "非空时按明文接收并加密保存，接口不返回密码；accountExpireAt、credentialsExpireAt 未提供时分别按配置的"
              + "账户、密码有效期（默认 90 天）从当前时间计算；reserved 未指定时默认 no。返回保存后的 UserVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回用户视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（如 username 为空）")
  })
  public UserVO create(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description =
                  "用户创建参数：username 必填；password 为空时由服务随机生成；accountExpireAt、"
                      + "credentialsExpireAt 为空时按配置默认时长计算；reserved 未指定时默认 no。",
              required = true)
          @Valid
          @RequestBody
          UserCreateDTO dto) {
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
  @Operation(
      summary = "更新用户",
      description =
          "按路径中的 user-id 查询用户，不存在时抛出错误码异常（422）；存在时把 UserUpdateDTO 的所有字段整体复制到实体"
              + "（BeanUtils.copyProperties，未提供的可选字段会被置为 null）并保存，其中 name、organizeId 必填。"
              + "返回更新后的 UserVO，不包含密码。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回用户视图"),
    @ApiResponse(responseCode = "400", description = "请求体校验失败（如 name、organizeId 为空）"),
    @ApiResponse(responseCode = "422", description = "用户不存在（ErrorCodeException）")
  })
  public UserVO update(
      @Parameter(description = "用户主键", required = true, example = "2113162438353489920")
          @PathVariable("user-id")
          String id,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "用户更新参数：name、organizeId 必填；未提供的可选字段在整体复制时会被置为 null。",
              required = true)
          @Valid
          @RequestBody
          UserUpdateDTO dto) {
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
  @Operation(
      summary = "为用户设置角色",
      description =
          "按 user-id 查询用户，不存在时抛出错误码异常（422）；存在时使用服务按角色编码集合查询到的角色覆盖该用户原有的"
              + "全部角色。查询只返回实际存在的角色，未匹配到角色的编码会被忽略且不报错；若没有任何编码匹配到角色，"
              + "则该用户的角色关联会被清空。返回更新后的 UserVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "设置成功，返回用户视图"),
    @ApiResponse(responseCode = "422", description = "用户不存在（ErrorCodeException）")
  })
  public UserVO addRoles(
      @Parameter(description = "用户主键", required = true, example = "2113162438353489920")
          @PathVariable("user-id")
          String id,
      @Parameter(
              description =
                  "角色编码集合；方法未标注 @RequestParam，Spring 将其作为同名请求参数（查询参数或表单参数）绑定为"
                      + " Set<String>，请使用单个 roles 参数并以逗号分隔多个编码，例如 roles=admin,user；"
                      + "不能通过 JSON 请求体传递",
              required = true,
              example = "admin,user")
          Set<String> roles) {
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
  @Operation(
      summary = "删除用户",
      description =
          "按 user-id 查找用户并删除，用户不存在时直接忽略并成功返回。若用户被标记为数据保留（reserved=yes），"
              + "删除前的实体回调会拒绝删除并抛出错误码异常（422）。删除成功时返回 204，无响应体。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体", content = @Content),
    @ApiResponse(responseCode = "422", description = "用户被标记为保留，禁止删除（ErrorCodeException）")
  })
  public void delete(
      @Parameter(description = "用户主键", required = true, example = "2113162438353489920")
          @PathVariable("user-id")
          String id) {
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
  @Operation(
      summary = "按主键查询用户",
      description = "按 user-id 查询用户，不存在时抛出错误码异常（422）；存在时返回 UserVO（不包含密码与角色集合）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回用户视图"),
    @ApiResponse(responseCode = "422", description = "用户不存在（ErrorCodeException）")
  })
  public UserVO getById(
      @Parameter(description = "用户主键", required = true, example = "2113162438353489920")
          @PathVariable("user-id")
          String id) {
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
  @Operation(
      summary = "按用户名查询用户",
      description = "按 username 精确查询用户，不存在时抛出账户不存在错误码异常（422）；存在时返回 UserVO。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回用户视图"),
    @ApiResponse(responseCode = "422", description = "账户不存在（ErrorCodeException，ACCOUNT_NOT_FOUND）")
  })
  public UserVO getByUsername(
      @Parameter(description = "用户名（登录账号）", required = true, example = "admin")
          @PathVariable("username")
          String username) {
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
  @Operation(
      summary = "查询用户关联的角色",
      description = "按 user-id 查询用户，不存在时抛出错误码异常（422）；存在时返回该用户当前关联的角色列表（RoleVO 列表，" + "集合顺序不保证）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回角色视图列表"),
    @ApiResponse(responseCode = "422", description = "用户不存在（ErrorCodeException）")
  })
  public List<RoleVO> getRolesById(
      @Parameter(description = "用户主键", required = true, example = "2113162438353489920")
          @PathVariable("user-id")
          String id) {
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
  @Operation(
      summary = "分页查询用户",
      description =
          "按 UserQuery 条件分页查询用户，查询条件以 AND 组合、为空时不参与筛选：name 按姓名模糊匹配；gender 精确匹配；"
              + "statuses 按用户状态集合 IN 匹配；accountExpire、credentialsExpire 匹配账户、密码过期时间不晚于当前时间加"
              + "指定时长的用户。分页与排序由 Spring Data Pageable 处理（page 从 0 开始，支持 size、sort）；服务未显式设置"
              + "默认排序。返回 PagedModel<UserVO>，每项通过 UserVO.withOrganize 填充所属组织 organize，不包含密码。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回用户分页结果"),
    @ApiResponse(responseCode = "400", description = "查询参数或分页参数绑定失败（如枚举、时间格式非法）")
  })
  public PagedModel<UserVO> getByPage(UserQuery query, Pageable pageable) {
    Page<UserEntity> entities = userService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(UserVO::withOrganize));
  }
}
