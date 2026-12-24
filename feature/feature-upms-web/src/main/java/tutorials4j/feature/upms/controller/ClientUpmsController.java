package tutorials4j.feature.upms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.feature.upms.model.ClientCreateDTO;
import tutorials4j.feature.upms.model.ClientUpdateDTO;
import tutorials4j.feature.upms.model.ClientVO;
import tutorials4j.feature.upms.service.ClientQuery;
import tutorials4j.feature.upms.service.ClientService;

/**
 * 客户端控制器，提供客户端配置的增删改查与分页查询接口。
 *
 * @author YunJiao Yang
 */
@Tag(
    name = "UPMS-客户端管理",
    description = "客户端配置的增删改查与分页查询接口。客户端保存 OAuth2 应用的标识、秘钥、授权范围、回调地址、grant_type 及 Token 时长与数量等配置。")
@RestController
@RequestMapping("/upms/clients")
@RequiredArgsConstructor
public class ClientUpmsController {
  private final ClientService clientService;

  /**
   * 创建客户端。
   *
   * @param dto 客户端创建参数
   * @return 创建后的客户端实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(
      summary = "创建客户端",
      description =
          "创建客户端并返回保存后的客户端视图对象。服务层将 ClientCreateDTO 的属性复制到新实体，先执行"
              + " UpmsFeatureManager 中注册的客户端默认值初始化逻辑，再保存；实体持久化前回调会补齐缺省值：clientSecret 为空时生成"
              + " UUID、isAutoConfirm 为空时置为 no、contractScopes/allowRedirectUris/allowGrantTypes 为空时置为空列表。请求体必须通过"
              + " @Valid 校验：clientName、contractScopes、allowRedirectUris、allowGrantTypes 必填。clientId 在实体中不可为空且受"
              + "唯一约束，请求未提供时是否自动生成取决于已注册的默认值初始化逻辑。")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "创建成功，返回保存后的客户端实体"),
    @ApiResponse(responseCode = "400", description = "请求体字段校验失败（clientName、授权集合等必填项为空）")
  })
  public ClientVO create(
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description =
                  "客户端创建参数；clientName、contractScopes、allowRedirectUris、allowGrantTypes 必填",
              required = true)
          @RequestBody
          ClientCreateDTO dto) {
    ClientEntity entity = clientService.create(dto);
    return ClientVO.of(entity);
  }

  /**
   * 更新指定客户端。
   *
   * @param id 客户端主键
   * @param dto 客户端更新参数
   * @return 更新后的客户端实体
   * @throws IllegalArgumentException dto 为 null 时抛出
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 客户端不存在时抛出
   */
  @PutMapping("{menu-id}")
  @Operation(
      summary = "更新客户端",
      description =
          "按主键查询并更新客户端，返回更新后的客户端视图对象；客户端不存在时抛出业务异常。服务层将 ClientUpdateDTO 的匹配属性复制到已有"
              + "实体（整体覆盖可复制属性，非局部更新），并在保存前再次执行客户端默认值初始化逻辑；请求体必须通过 @Valid 校验"
              + "（clientName、contractScopes、allowRedirectUris、allowGrantTypes 必填）。ClientUpdateDTO 不包含 clientId 与"
              + " clientSecret，请求不会直接修改这两个字段（默认值初始化逻辑仍可能补全空值）。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "更新成功，返回更新后的客户端实体"),
    @ApiResponse(responseCode = "400", description = "请求体字段校验失败（clientName、授权集合等必填项为空）"),
    @ApiResponse(responseCode = "422", description = "客户端不存在时抛出业务异常")
  })
  public ClientVO update(
      @Parameter(description = "客户端主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id,
      @Valid
          @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description =
                  "客户端更新参数；clientName、contractScopes、allowRedirectUris、allowGrantTypes 必填",
              required = true)
          @RequestBody
          ClientUpdateDTO dto) {
    ClientEntity entity = clientService.update(id, dto);
    return ClientVO.of(entity);
  }

  /**
   * 删除指定客户端。
   *
   * @param id 客户端主键
   */
  @DeleteMapping("{menu-id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(
      summary = "删除客户端",
      description =
          "按主键删除客户端，成功返回 204 且无响应体；客户端不存在时静默成功（幂等）。若客户端被标记为保留数据（reserved=yes），"
              + "实体删除回调会拒绝删除并抛出业务异常。")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
    @ApiResponse(responseCode = "422", description = "客户端为保留数据（reserved=yes）时拒绝删除")
  })
  public void delete(
      @Parameter(description = "客户端主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id) {
    clientService.delete(id);
  }

  /**
   * 按主键查询客户端。
   *
   * @param id 客户端主键
   * @return 客户端实体
   * @throws tutorials4j.toolkit.core.exception.ErrorCodeException 客户端不存在时抛出
   */
  @GetMapping("{menu-id}")
  @Operation(summary = "按主键查询客户端", description = "按主键查询客户端并返回客户端实体；客户端不存在时抛出业务异常。")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "查询成功，返回客户端实体"),
    @ApiResponse(responseCode = "422", description = "客户端不存在时抛出业务异常")
  })
  public ClientVO getById(
      @Parameter(description = "客户端主键", required = true, example = "1850000000000000000")
          @PathVariable("menu-id")
          String id) {
    ClientEntity entity = clientService.fetchById(id);
    return ClientVO.of(entity);
  }

  /**
   * 分页查询客户端。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 客户端分页结果
   */
  @GetMapping("page")
  @Operation(
      summary = "分页查询客户端",
      description =
          "按查询条件分页查询客户端。筛选条件：clientId 精确匹配、clientName 包含匹配（两侧自动补 %）、subjectId 精确匹配、"
              + "isNewRefresh/isAutoConfirm/enabled/reserved 精确匹配，字符串条件为空白时忽略，所有有效条件通过 AND 组合。分页参数由"
              + " Spring Data Pageable 提供（page、size，可通过 sort 指定 ClientEntity 属性排序）。返回 PagedModel<ClientEntity>，"
              + "不额外构造视图对象。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回客户端分页结果")})
  public PagedModel<ClientVO> getByPage(ClientQuery query, Pageable pageable) {
    var entities = clientService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(ClientVO::of));
  }
}
