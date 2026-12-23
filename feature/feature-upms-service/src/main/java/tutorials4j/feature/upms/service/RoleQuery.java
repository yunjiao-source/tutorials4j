package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.RoleSpecification.codeEqual;
import static tutorials4j.feature.upms.service.RoleSpecification.codeLike;
import static tutorials4j.feature.upms.service.RoleSpecification.createdDateGte;
import static tutorials4j.feature.upms.service.RoleSpecification.createdDateLte;
import static tutorials4j.feature.upms.service.RoleSpecification.descriptionLike;
import static tutorials4j.feature.upms.service.RoleSpecification.enabledEqual;
import static tutorials4j.feature.upms.service.RoleSpecification.nameLike;
import static tutorials4j.feature.upms.service.RoleSpecification.reservedEqual;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import tutorials4j.feature.upms.entity.RoleEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 角色查询条件，封装关键字、编码、启用状态、保留标识及创建时间范围等筛选字段。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleQuery extends BaseQuery<RoleEntity> {
  private String keyword;
  private String code;
  private Instant createdDateBegin;
  private Instant createdDateEnd;
  private YesNoEnum enabled;
  private YesNoEnum reserved;

  /** 根据当前查询字段构建角色筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(
            StringUtils.isNotBlank(keyword),
            codeLike(keyword).or(nameLike(keyword)).or(descriptionLike(keyword)))
        .addSpec(codeEqual(code))
        .addSpec(enabledEqual(enabled))
        .addSpec(reservedEqual(reserved))
        .addSpec(createdDateGte(createdDateBegin))
        .addSpec(createdDateLte(createdDateEnd));
  }
}
