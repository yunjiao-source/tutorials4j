package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.UserSpecification.accountExpireAt;
import static tutorials4j.feature.upms.service.UserSpecification.credentialsExpireAt;
import static tutorials4j.feature.upms.service.UserSpecification.genderEqual;
import static tutorials4j.feature.upms.service.UserSpecification.nameLike;
import static tutorials4j.feature.upms.service.UserSpecification.statusIn;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Duration;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.upms.entity.UserEntity;
import tutorials4j.toolkit.core.model.GenderEnum;
import tutorials4j.toolkit.core.model.UserStatus;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 用户查询条件，封装用户名、性别、状态及账号与凭据过期时间等筛选字段。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户分页查询条件，封装姓名、性别、状态及账号与凭据过期时间等筛选字段；各条件以 AND 组合，字段为空时不参与筛选。")
public class UserQuery extends BaseQuery<UserEntity> {
  @Schema(description = "姓名模糊匹配（包含匹配），空白时不生效", example = "管理员")
  private String name;

  @Schema(description = "性别精确匹配，取值为 male 或 female", example = "male")
  private GenderEnum gender;

  @Schema(
      description = "用户状态集合，按 IN 匹配；查询参数可重复传入或使用逗号分隔（如 statuses=active&statuses=locked），为空时不生效",
      example = "active")
  private Set<UserStatus> statuses;

  @Schema(
      description = "账户过期时间筛选时长；匹配账户过期时间不晚于当前时间加该时长的用户，使用 ISO-8601 时长（如 P30D）",
      example = "P30D")
  private Duration accountExpire;

  @Schema(
      description = "密码过期时间筛选时长；匹配密码过期时间不晚于当前时间加该时长的用户，使用 ISO-8601 时长（如 P30D）",
      example = "P30D")
  private Duration credentialsExpire;

  /** 根据当前查询字段构建用户筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(nameLike(name))
        .addSpec(genderEqual(gender))
        .addSpec(statusIn(statuses))
        .addSpec(accountExpireAt(accountExpire))
        .addSpec(credentialsExpireAt(credentialsExpire));
  }
}
