package tutorials4j.feature.upms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tutorials4j.feature.upms.entity.AuthHistoryEntity;
import tutorials4j.feature.upms.model.AuthHistoryVO;
import tutorials4j.feature.upms.service.AuthHistoryQuery;
import tutorials4j.feature.upms.service.AuthHistoryService;

/**
 * 认证历史控制器，提供认证历史的分页查询接口。
 *
 * @author Yun Jiao
 */
@Tag(name = "UPMS-认证历史", description = "认证历史的分页查询接口。认证历史记录登录 IP、地区、终端、浏览器、认证状态与认证时间，并关联用户。")
@RestController
@RequestMapping("/upms/auth-histories")
@RequiredArgsConstructor
public class AuthHistoryUpmsController {
  private final AuthHistoryService authHistoryService;

  /**
   * 分页查询认证历史记录，并补充每条记录关联的用户信息。
   *
   * @param query 查询条件
   * @param pageable 分页参数
   * @return 认证历史分页结果
   */
  @GetMapping("page")
  @Operation(
      summary = "分页查询认证历史",
      description =
          "按查询条件分页查询认证历史记录，并补充每条记录关联的用户信息。筛选条件：userId 精确匹配关联用户主键（未提供时忽略）；"
              + "username 精确匹配关联用户名（空白时忽略）；userFullName 包含匹配关联用户姓名（两侧自动补 %，空白时忽略）；"
              + "authStatusSet 匹配认证状态集合；createdTimeBegin 与 createdTimeEnd 为认证时间闭区间（>= 与 <=）；所有有效条件通过"
              + " AND 组合。不指定默认排序，分页参数由 Spring Data Pageable 提供（page、size，可通过 sort 指定 AuthHistoryEntity"
              + " 属性排序）。返回 PagedModel<AuthHistoryVO>，每条记录通过 AuthHistoryVO.withUser 填充关联用户 user（UserVO），"
              + "用户不存在时不填充。")
  @ApiResponses({@ApiResponse(responseCode = "200", description = "查询成功，返回认证历史分页结果")})
  public PagedModel<AuthHistoryVO> getByPage(AuthHistoryQuery query, Pageable pageable) {
    Page<AuthHistoryEntity> entities = authHistoryService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(AuthHistoryVO::withUser));
  }
}
