package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.service.DictDataSpecification.allRoot;
import static tutorials4j.feature.basic.service.DictDataSpecification.codeEqual;
import static tutorials4j.feature.basic.service.DictDataSpecification.descriptionLike;
import static tutorials4j.feature.basic.service.DictDataSpecification.dictTypeIdEqual;
import static tutorials4j.feature.basic.service.DictDataSpecification.enabledEqual;
import static tutorials4j.feature.basic.service.DictDataSpecification.nameLike;
import static tutorials4j.feature.basic.service.DictDataSpecification.parentIdEqual;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.basic.entity.DictDataEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 字典数据查询条件，支持按根节点、父节点、名称、编码、描述、启用状态和所属字典类型过滤。
 *
 * @author Yun Jiao
 */
@Schema(description = "字典数据查询条件，支持按根节点、父节点、名称、编码、描述、启用状态和所属字典类型过滤；空白字符串条件不生效，多个条件以 AND 组合。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DictDataQuery extends BaseQuery<DictDataEntity> {
  @Schema(description = "根节点过滤：yes 时仅匹配 parent 为空的根字典数据；no 或不传时不追加根节点条件（不会排除子节点）", example = "yes")
  private YesNoEnum allRoot;

  @Schema(description = "父级字典数据标识，精确匹配；空白时不生效", example = "1000")
  private String parentId;

  @Schema(description = "数据名称关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "男")
  private String name;

  @Schema(description = "数据编码，精确匹配；空白时不生效", example = "male")
  private String code;

  @Schema(description = "数据描述关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "性别")
  private String description;

  @Schema(description = "启用状态，精确匹配；取值 yes/no，不传时不过滤", example = "yes")
  private YesNoEnum enabled;

  @Schema(description = "所属字典类型标识，精确匹配；空白时不生效", example = "2001")
  private String dictTypeId;

  /** 将当前查询字段组装为 JPA 查询条件。 */
  @Override
  protected void addSpec() {
    addSpec(YesNoEnum.isTrue(allRoot), allRoot())
        .addSpec(parentIdEqual(parentId))
        .addSpec(nameLike(name))
        .addSpec(codeEqual(code))
        .addSpec(dictTypeIdEqual(dictTypeId))
        .addSpec(descriptionLike(description))
        .addSpec(enabledEqual(enabled));
  }
}
