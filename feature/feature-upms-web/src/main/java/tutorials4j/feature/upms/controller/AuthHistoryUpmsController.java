package tutorials4j.feature.upms.controller;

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
  public PagedModel<AuthHistoryVO> getByPage(AuthHistoryQuery query, Pageable pageable) {
    Page<AuthHistoryEntity> entities = authHistoryService.findByPage(query, pageable);
    return new PagedModel<>(entities.map(AuthHistoryVO::withUser));
  }
}
