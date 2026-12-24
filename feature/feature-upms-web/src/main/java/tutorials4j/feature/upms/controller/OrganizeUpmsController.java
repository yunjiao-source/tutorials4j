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
@Tag(
    name = "UPMS-组织管理",
    description =
        "组织的增删改查、关联角色查询、子组织查询、根组织查询、树形查询与分页查询接口。组织通过 parentId 组成树形结构，通过 roles 关联角色，分类区分为公司与部门。")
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
  @Operation(
      summary = "创建组织",
      description =
          "创建组织并返回创建后的组织视图。若 parentId 非空白，则按主键查询父组织并建立父子关系，父组织不存在时抛出业务异常；"
              + "parentId 为空时创建根组织。持久化前补全默认启用状态（enabled=yes）、保留标记（reserved=no），并计算 fullName"
              + "（父级完整名称/当前名称，根组织的 fullName 即 name）。请求体必须通过 @Valid 校验（name、code、ordered、"
              + "category 必填）。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回创建后的组织视图"),
    @ApiResponse(responseCode = "400", description = "请求体字段校验失败（name、code、ordered、category 为空）"),
    @ApiResponse(responseCode = "422", description = "父组织不存在时抛出业务异常")
  })
  public OrganizeVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "组织创建参数；name、code、ordered、category 必填",
              required = true)
          @RequestBody
          OrganizeDTO dto) {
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
  @Operation(
      summary = "更新组织",
      description =
          "按主键查询并更新组织，返回更新后的组织视图；组织不存在时抛出业务异常。服务层将 OrganizeDTO 的匹配属性复制到已有实体"
              + "（整体覆盖可复制属性，非局部更新）后保存，持久化前按现有父级完整名称与当前名称重新计算 fullName。DTO 中的 parentId"
              + " 不会重新绑定父组织，已有父子关系保持不变。请求体必须通过 @Valid 校验（name、code、ordered、category 必填）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的组织视图"),
    @ApiResponse(responseCode = "400", description = "请求体字段校验失败（name、code、ordered、category 为空）"),
    @ApiResponse(responseCode = "422", description = "组织不存在时抛出业务异常")
  })
  public OrganizeVO update(
      @Parameter(description = "组织主键", required = true, example = "1850000000000000000")
          @PathVariable("organize-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "组织更新参数；name、code、ordered、category 必填",
              required = true)
          @RequestBody
          OrganizeDTO dto) {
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
  @Operation(
      summary = "删除组织",
      description =
          "按主键删除组织，成功返回 204 且无响应体；组织不存在时静默成功（幂等）。删除前会检查是否存在以该主键为 parentId 的下级组织，"
              + "存在时拒绝删除并抛出业务异常；若组织被标记为保留数据（reserved=yes），实体删除回调也会拒绝删除并抛出业务异常。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "存在下级组织，或组织为保留数据（reserved=yes）时拒绝删除")
  })
  public void delete(
      @Parameter(description = "组织主键", required = true, example = "1850000000000000000")
          @PathVariable("organize-id")
          String id) {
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
  @Operation(
      summary = "按主键查询组织",
      description = "按主键查询组织并返回组织视图；组织不存在时抛出业务异常。返回的 OrganizeVO 不填充 parent 字段。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回组织视图"),
    @ApiResponse(responseCode = "422", description = "组织不存在时抛出业务异常")
  })
  public OrganizeVO getById(
      @Parameter(description = "组织主键", required = true, example = "1850000000000000000")
          @PathVariable("organize-id")
          String id) {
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
  @Operation(
      summary = "分页查询组织",
      description =
          "按查询条件分页查询组织，并补充每条组织的直接父级信息。筛选条件：allRoot=yes 时仅根组织（parent 为 null）、parentId 精确匹配、"
              + "name 包含匹配（两侧自动补 %）、enabled 精确匹配，字符串条件为空白时忽略，所有有效条件通过 AND 组合。分页参数由 Spring Data"
              + " Pageable 提供（page、size，可通过 sort 指定 OrganizeEntity 属性排序）。返回 PagedModel<OrganizeVO>，每个元素通过"
              + " OrganizeVO.withParent 填充直接父级 parent（不递归填充其父级）。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回组织分页结果")})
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
  @Operation(
      summary = "查询组织关联角色",
      description =
          "按主键查询组织并返回其关联角色列表；组织不存在时抛出业务异常。角色来自 OrganizeEntity.roles（由角色侧 organizes 关联维护的"
              + "多对多关系），转换为 RoleVO 列表；角色集合为 HashSet，返回顺序不保证。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回角色视图列表"),
    @ApiResponse(responseCode = "422", description = "组织不存在时抛出业务异常")
  })
  public List<RoleVO> getRolesById(
      @Parameter(description = "组织主键", required = true, example = "1850000000000000000")
          @PathVariable("organize-id")
          String id) {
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
  @Operation(
      summary = "查询直接子组织",
      description =
          "按主键查询组织并返回其直接子组织列表，不递归展开；组织不存在时抛出业务异常。子组织来自 OrganizeEntity.children，"
              + "该集合按排序值升序（ordered ASC）排序，并转换为 OrganizeVO 列表（不填充 parent 字段）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回子组织视图列表"),
    @ApiResponse(responseCode = "422", description = "组织不存在时抛出业务异常")
  })
  public List<OrganizeVO> getChildrenById(
      @Parameter(description = "组织主键", required = true, example = "1850000000000000000")
          @PathVariable("organize-id")
          String id) {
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
  @Operation(
      summary = "查询根组织列表",
      description =
          "查询根组织列表。方法固定将 allRoot 设为 yes（仅 parent 为 null 的组织），请求中传入的 allRoot 不生效；其余查询条件"
              + "（parentId 精确匹配、name 包含匹配、enabled 精确匹配）按 AND 组合生效。不指定排序，最多返回 BaseQuery 默认上限"
              + " 4000 条；返回 OrganizeVO 列表，不填充 parent 字段。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回根组织视图列表")})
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
  @Operation(
      summary = "查询组织列表",
      description =
          "按查询条件查询组织列表，不构建树。allRoot=yes 时仅根组织（parent 为 null）；parentId 精确匹配；name 包含匹配（两侧自动补"
              + " %）；enabled 精确匹配；字符串条件为空白时忽略，所有有效条件通过 AND 组合。不指定排序，最多返回 BaseQuery 默认上限"
              + " 4000 条；返回 OrganizeVO 列表，不填充 parent 字段。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回组织视图列表")})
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
  @Operation(
      summary = "以树形结构查询组织",
      description =
          "按查询条件查询组织并构建树；不强制设置 allRoot，筛选规则与组织列表一致（所有有效条件通过 AND 组合）。树节点 id 为组织主键、"
              + "parentId 为父级组织标识、name 为组织名称、ordered 非空时写入权重；extra 包含 disabled、shortName、fullName、code、"
              + "ordered、category，其中 disabled 为 YesNoEnum.isTrue(enabled) 的布尔结果（按当前实现，enabled=yes 时为 true）。"
              + "构树不额外排序，父级未被查询结果包含的节点成为顶层节点；默认最多返回 4000 个节点。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回组织树节点列表")})
  public List<Tree<String>> getTree(OrganizeQuery query) {
    List<OrganizeEntity> entities = organizeService.findAll(query);
    return OrganizeVO.toTree(OrganizeVO.of(entities));
  }
}
