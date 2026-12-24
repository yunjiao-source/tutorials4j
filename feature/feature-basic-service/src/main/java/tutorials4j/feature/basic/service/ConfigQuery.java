package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.service.ConfigSpecification.categoryEqual;
import static tutorials4j.feature.basic.service.ConfigSpecification.descriptionLike;
import static tutorials4j.feature.basic.service.ConfigSpecification.enabledEqual;
import static tutorials4j.feature.basic.service.ConfigSpecification.keyLike;
import static tutorials4j.feature.basic.service.ConfigSpecification.nameLike;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.basic.entity.ConfigEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 系统配置查询条件，支持按名称、键、分类、描述和启用状态过滤。
 *
 * @author Yun Jiao
 */
@Schema(description = "系统配置查询条件，支持按名称、键、分类、描述和启用状态过滤；空白字符串条件不生效，多个条件以 AND 组合。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfigQuery extends BaseQuery<ConfigEntity> {
  @Schema(description = "配置名称关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "站点")
  private String name;

  @Schema(description = "配置键关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "site")
  private String key;

  @Schema(
      description =
          "配置分类关键字，实际按 LIKE %关键字% 模糊匹配（ConfigSpecification.categoryEqual 内部使用 like）；空白时不生效",
      example = "site")
  private String category;

  @Schema(description = "配置描述关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "显示")
  private String description;

  @Schema(description = "启用状态，精确匹配；取值 yes/no，不传时不过滤", example = "yes")
  private YesNoEnum enabled;

  /** 将当前查询字段组装为 JPA 查询条件。 */
  @Override
  protected void addSpec() {
    addSpec(nameLike(name))
        .addSpec(keyLike(key))
        .addSpec(categoryEqual(category))
        .addSpec(descriptionLike(description))
        .addSpec(enabledEqual(enabled));
  }
}
