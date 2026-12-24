package tutorials4j.feature.upms.controller;

import cn.hutool.core.lang.tree.Tree;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@Tag(
    name = "UPMS-菜单管理",
    description =
        "菜单的增删改查、关联角色查询、子菜单查询、根菜单查询、路由查询、树形查询与分页查询接口。菜单通过 parentId 组成树形结构，通过 roles 关联角色，支持外链、内嵌页面、目录、按钮和菜单类型。")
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
  @Operation(
      summary = "创建菜单",
      description =
          "创建菜单并返回创建后的菜单视图。若 parentId 非空白，则按主键查询父菜单并建立父子关系，父菜单不存在时抛出业务异常；"
              + "parentId 为空时创建根菜单。持久化前补全默认启用状态（enabled=yes）、保留标记（reserved=no），并按"
              + "“父级完整标题/当前标题”计算 fullTitle（根菜单的 fullTitle 即 title）。请求体必须通过 @Valid 校验"
              + "（path、name 必填）。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回创建后的菜单视图"),
    @ApiResponse(responseCode = "400", description = "请求体字段校验失败（path、name 为空）"),
    @ApiResponse(responseCode = "422", description = "父菜单不存在时抛出业务异常")
  })
  public MenuVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "菜单创建参数；path 与 name 必填",
              required = true)
          @RequestBody
          MenuDTO dto) {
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
  @Operation(
      summary = "更新菜单",
      description =
          "按主键查询并更新菜单，返回更新后的菜单视图；菜单不存在时抛出业务异常。服务层将 MenuDTO 的匹配属性复制到已有实体"
              + "（整体覆盖可复制属性，非局部更新）后保存，持久化前按父级完整标题与当前标题重新计算 fullTitle。DTO 中的"
              + " parentId 不会重新绑定父菜单，已有父子关系保持不变。请求体必须通过 @Valid 校验（path、name 必填）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的菜单视图"),
    @ApiResponse(responseCode = "400", description = "请求体字段校验失败（path、name 为空）"),
    @ApiResponse(responseCode = "422", description = "菜单不存在时抛出业务异常")
  })
  public MenuVO update(
      @Parameter(description = "菜单主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "菜单更新参数；path 与 name 必填",
              required = true)
          @RequestBody
          MenuDTO dto) {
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
  @Operation(
      summary = "删除菜单",
      description =
          "按主键删除菜单，成功返回 204 且无响应体；菜单不存在时静默成功（幂等）。若菜单被标记为保留数据（reserved=yes），"
              + "实体删除回调会拒绝删除并抛出业务异常。服务层未对子菜单或角色关联做删除前校验，也不会级联删除子菜单。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "菜单为保留数据（reserved=yes）时拒绝删除")
  })
  public void delete(
      @Parameter(description = "菜单主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id) {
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
  @Operation(summary = "按主键查询菜单", description = "按主键查询菜单并返回菜单视图；菜单不存在时抛出业务异常。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回菜单视图"),
    @ApiResponse(responseCode = "422", description = "菜单不存在时抛出业务异常")
  })
  public MenuVO getById(
      @Parameter(description = "菜单主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id) {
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
  @Operation(
      summary = "查询菜单关联角色",
      description =
          "按主键查询菜单并返回其关联角色列表；菜单不存在时抛出业务异常。角色来自 MenuEntity.roles（由角色侧 menus 关联维护的多对多关系），"
              + "转换为 RoleVO 列表；角色集合为 HashSet，返回顺序不保证。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回角色视图列表"),
    @ApiResponse(responseCode = "422", description = "菜单不存在时抛出业务异常")
  })
  public List<RoleVO> getRolesById(
      @Parameter(description = "菜单主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id) {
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
  @Operation(
      summary = "查询直接子菜单",
      description =
          "按主键查询菜单并返回其直接子菜单列表，不递归展开；菜单不存在时抛出业务异常。子菜单来自 MenuEntity.children，"
              + "该集合按路由路径升序（path ASC）排序，并转换为 MenuVO 列表。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回子菜单视图列表"),
    @ApiResponse(responseCode = "422", description = "菜单不存在时抛出业务异常")
  })
  public List<MenuVO> getChildrenById(
      @Parameter(description = "菜单主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id) {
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
  @Operation(
      summary = "查询根菜单列表",
      description =
          "查询根菜单列表。方法固定将 allRoot 设为 yes（仅 parent 为 null 的菜单）并覆盖 typesNotIn 为 button（排除按钮类型），"
              + "请求中传入的 allRoot 与 typesNotIn 不生效；其余查询条件（id、parentId、name、path、nameLike、pathLike、"
              + "titleLike、enabled、typesIn）按 AND 组合生效。不指定排序，最多返回 BaseQuery 默认上限 4000 条；返回 MenuVO 列表。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回根菜单视图列表")})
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
  @Operation(
      summary = "查询路由菜单树",
      description =
          "查询菜单并构建路由树。方法会覆盖 typesNotIn 为 button（排除按钮类型），但不会强制过滤启用状态，可通过 enabled 条件"
              + "只取启用菜单；其余查询条件按 AND 组合生效。查询结果经 MenuVO.toTree 构建：节点 id 为菜单主键、parentId 为父级菜单标识、"
              + "name 为路由名称，order 非空时写入权重；extra 包含 pid、path、name、fullTitle、component、redirect、type、reserved、"
              + "enabled 及 meta。meta 仅在字段非空时写入 activeIcon、activePath、affixTab、affixTabOrder、authority（按逗号拆分为数组）、"
              + "badge、badgeType、badgeVariants、hideChildrenInMenu、hideInBreadcrumb、hideInMenu、hideInTab、icon、iframeSrc、"
              + "keepAlive、link、maxNumOfOpenTab、noBasicLayout、openInNewWindow、order、query、title。构树不额外排序，父级未被查询结果"
              + "包含的节点成为顶层节点；默认最多返回 4000 个节点。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回路由菜单树节点列表")})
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
  @Operation(
      summary = "查询菜单列表",
      description =
          "按查询条件查询菜单列表，不构建树。id、parentId、name、path 精确匹配，nameLike、pathLike、titleLike 包含匹配（两侧自动补 %），"
              + "字符串条件为空白时忽略；enabled 精确匹配；typesIn 匹配类型属于集合的菜单，typesNotIn 匹配类型不属于集合的菜单，集合为空时忽略；"
              + "allRoot=yes 时仅根菜单；所有有效条件通过 AND 组合。不指定排序，最多返回 BaseQuery 默认上限 4000 条；返回 MenuVO 列表。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回菜单视图列表")})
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
  @Operation(
      summary = "统计菜单数量",
      description = "按查询条件统计菜单数量，筛选逻辑与菜单列表一致，所有有效条件通过 AND 组合；计数不受列表查询记录数上限影响。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "统计成功，返回符合条件的菜单数量")})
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
  @Operation(
      summary = "以树形结构查询菜单",
      description =
          "按查询条件查询菜单并构建树；不强制排除按钮类型，也不强制过滤启用状态，筛选规则与菜单列表一致（所有有效条件通过 AND 组合）。"
              + "树节点 id 为菜单主键、parentId 为父级菜单标识、name 为路由名称、order 非空时写入权重；extra 包含 pid、path、name、"
              + "fullTitle、component、redirect、type、reserved、enabled 及 meta。meta 仅在字段非空时写入 activeIcon、activePath、"
              + "affixTab、affixTabOrder、authority（按逗号拆分为数组）、badge、badgeType、badgeVariants、hideChildrenInMenu、"
              + "hideInBreadcrumb、hideInMenu、hideInTab、icon、iframeSrc、keepAlive、link、maxNumOfOpenTab、noBasicLayout、"
              + "openInNewWindow、order、query、title。构树不额外排序，父级未被查询结果包含的节点成为顶层节点；默认最多返回 4000 个节点。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回菜单树节点列表")})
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
  @Operation(
      summary = "分页查询菜单",
      description =
          "按查询条件分页查询菜单，筛选规则与菜单列表一致（所有有效条件通过 AND 组合），不强制排除按钮类型。分页参数由 Spring Data"
              + " Pageable 提供（page、size，可通过 sort 指定 MenuEntity 属性排序）。返回 PagedModel<MenuVO>，内容由 Page<MenuEntity>"
              + " 映射为 MenuVO，并包含分页元数据。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回菜单分页结果")})
  public PagedModel<MenuVO> getByPage(MenuQuery query, Pageable pageable) {
    Page<MenuEntity> entities = menuService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(MenuVO::of));
  }
}
