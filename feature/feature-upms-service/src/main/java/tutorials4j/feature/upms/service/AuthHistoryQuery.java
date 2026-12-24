package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.AuthHistorySpecification.authStatusIn;
import static tutorials4j.feature.upms.service.AuthHistorySpecification.createdTimeGte;
import static tutorials4j.feature.upms.service.AuthHistorySpecification.createdTimeLte;
import static tutorials4j.feature.upms.service.AuthHistorySpecification.userFullNameLike;
import static tutorials4j.feature.upms.service.AuthHistorySpecification.userIdEqual;
import static tutorials4j.feature.upms.service.AuthHistorySpecification.usernameEqual;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.core.model.AuthStatus;
import tutorials4j.feature.upms.entity.AuthHistoryEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 认证历史查询条件，封装用户、认证状态及创建时间范围等筛选字段。
 *
 * @author YunJiao Yang
 */
@Schema(description = "认证历史查询条件，封装用户标识、用户名、用户姓名、认证状态集合及认证时间范围等筛选字段；所有有效条件通过 AND 组合，认证时间范围为闭区间。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthHistoryQuery extends BaseQuery<AuthHistoryEntity> {
  @Schema(description = "关联用户主键，精确匹配；未提供时忽略", example = "1850000000000000000")
  private String userId;

  @Schema(description = "关联用户用户名，精确匹配；空白时忽略", example = "admin")
  private String username;

  @Schema(description = "关联用户姓名，包含匹配（两侧自动补 %）；空白时忽略", example = "管理员")
  private String userFullName;

  @Schema(description = "认证状态集合，匹配状态属于集合的记录", example = "success,fail")
  private Set<AuthStatus> authStatusSet;

  @Schema(description = "认证时间下限（含），ISO-8601 格式；未提供时忽略", example = "2025-01-01T00:00:00Z")
  private Instant createdTimeBegin;

  @Schema(description = "认证时间上限（含），ISO-8601 格式；未提供时忽略", example = "2025-01-31T23:59:59Z")
  private Instant createdTimeEnd;

  /** 根据当前查询字段构建认证历史筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(userIdEqual(userId))
        .addSpec(usernameEqual(username))
        .addSpec(userFullNameLike(userFullName))
        .addSpec(authStatusIn(authStatusSet))
        .addSpec(createdTimeGte(createdTimeBegin))
        .addSpec(createdTimeLte(createdTimeEnd));
  }
}
