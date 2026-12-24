package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.OrganizeSpecification.allRoot;
import static tutorials4j.feature.upms.service.OrganizeSpecification.enabledEqual;
import static tutorials4j.feature.upms.service.OrganizeSpecification.nameLike;
import static tutorials4j.feature.upms.service.OrganizeSpecification.parentIdEqual;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.upms.entity.OrganizeEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 组织查询条件，封装根组织标识、父组织、名称及启用状态等筛选字段。
 *
 * @author Yun Jiao
 */
@Schema(description = "组织查询条件，封装根组织标识、父组织、名称及启用状态等筛选字段；所有有效条件通过 AND 组合，名称与字符串条件为空白时忽略。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizeQuery extends BaseQuery<OrganizeEntity> {
  @Schema(description = "为 yes 时仅查询根组织（parent 为 null）；为 no 或空时不限制", example = "yes")
  private YesNoEnum allRoot;

  @Schema(description = "父级组织标识，精确匹配；空白时忽略", example = "10000")
  private String parentId;

  @Schema(description = "组织名称，包含匹配（两侧自动补 %）；空白时忽略", example = "研发")
  private String name;

  @Schema(description = "启用状态，精确匹配", example = "yes")
  private YesNoEnum enabled;

  /** 根据当前查询字段构建组织筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(parentIdEqual(parentId))
        .addSpec(YesNoEnum.isTrue(allRoot), allRoot())
        .addSpec(nameLike(name))
        .addSpec(enabledEqual(enabled));
  }
}
