package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.RoleSpecification.codeEqual;
import static tutorials4j.feature.upms.service.RoleSpecification.codeLike;
import static tutorials4j.feature.upms.service.RoleSpecification.createdDateGte;
import static tutorials4j.feature.upms.service.RoleSpecification.createdDateLte;
import static tutorials4j.feature.upms.service.RoleSpecification.descriptionLike;
import static tutorials4j.feature.upms.service.RoleSpecification.enabledEqual;
import static tutorials4j.feature.upms.service.RoleSpecification.nameLike;
import static tutorials4j.feature.upms.service.RoleSpecification.reservedEqual;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "角色查询条件，封装关键字、编码、启用状态、保留标识及创建时间范围等筛选字段；各条件以 AND 组合，字段为空时不参与筛选。")
public class RoleQuery extends BaseQuery<RoleEntity> {
  @Schema(description = "关键字；非空白时对角色编码、名称、描述做模糊匹配（三者 OR），空白时不生效", example = "admin")
  private String keyword;

  @Schema(description = "角色编码精确匹配", example = "admin")
  private String code;

  @Schema(description = "创建时间下限（含），ISO-8601 时间", example = "2026-01-01T00:00:00Z")
  private Instant createdDateBegin;

  @Schema(description = "创建时间上限（含），ISO-8601 时间", example = "2026-12-31T23:59:59Z")
  private Instant createdDateEnd;

  @Schema(description = "启用状态精确匹配，取值为 yes 或 no", example = "yes")
  private YesNoEnum enabled;

  @Schema(description = "数据保留标记精确匹配，取值为 yes 或 no", example = "no")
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
