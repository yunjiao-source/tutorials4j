package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.service.CompanySpecification.companyTypeLike;
import static tutorials4j.feature.basic.service.CompanySpecification.nameLike;
import static tutorials4j.feature.basic.service.CompanySpecification.shortNameLike;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.basic.entity.CompanyEntity;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 公司查询条件，支持按公司名称、简称和公司类型过滤。
 *
 * @author Yun Jiao
 */
@Schema(description = "公司查询条件，支持按公司名称、简称和公司类型模糊过滤；空白条件不参与过滤，多个条件以 AND 组合。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyQuery extends BaseQuery<CompanyEntity> {
  @Schema(description = "公司名称关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "科技")
  private String name;

  @Schema(description = "公司简称关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "科技")
  private String shortName;

  @Schema(description = "公司类型关键字，按 LIKE %关键字% 模糊匹配；空白时不生效", example = "有限责任")
  private String companyType;

  /** 将当前查询字段组装为 JPA 查询条件。 */
  @Override
  protected void addSpec() {
    addSpec(nameLike(name)).addSpec(shortNameLike(shortName)).addSpec(companyTypeLike(companyType));
  }
}
