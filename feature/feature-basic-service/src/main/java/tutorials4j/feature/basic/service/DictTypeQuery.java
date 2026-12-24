package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.service.DictTypeSpecification.allRoot;
import static tutorials4j.feature.basic.service.DictTypeSpecification.codeLike;
import static tutorials4j.feature.basic.service.DictTypeSpecification.descriptionLike;
import static tutorials4j.feature.basic.service.DictTypeSpecification.enabledEqual;
import static tutorials4j.feature.basic.service.DictTypeSpecification.nameLike;
import static tutorials4j.feature.basic.service.DictTypeSpecification.parentIdEqual;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.basic.entity.DictTypeEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 字典类型查询条件，支持按根节点、父节点、名称、编码、描述和启用状态过滤。
 *
 * @author Yun Jiao
 */
@Schema(description = "字典类型查询条件，支持按根节点、父节点、名称、编码、描述和启用状态过滤；空白字符串条件不生效，多个条件以 AND 组合。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DictTypeQuery extends BaseQuery<DictTypeEntity> {
  @Schema(description = "根节点过滤：yes 时仅匹配 parent 为空的根字典类型；no 或不传时不追加根节点条件（不会排除子节点）", example = "yes")
  private YesNoEnum allRoot;

  @Schema(description = "父级字典类型标识，精确匹配；空白时不生效", example = "2000")
  private String parentId;

  @Schema(description = "字典类型名称关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "性别")
  private String name;

  @Schema(description = "字典类型编码关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "gen")
  private String code;

  @Schema(description = "字典类型描述关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "性别")
  private String description;

  @Schema(description = "启用状态，精确匹配；取值 yes/no，不传时不过滤", example = "yes")
  private YesNoEnum enabled;

  /** 将当前查询字段组装为 JPA 查询条件。 */
  @Override
  protected void addSpec() {
    addSpec(YesNoEnum.isTrue(allRoot), allRoot())
        .addSpec(parentIdEqual(parentId))
        .addSpec(nameLike(name))
        .addSpec(codeLike(code))
        .addSpec(descriptionLike(description))
        .addSpec(enabledEqual(enabled));
  }
}
