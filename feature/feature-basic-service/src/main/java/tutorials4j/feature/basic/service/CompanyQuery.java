package tutorials4j.feature.basic.service;

import static tutorials4j.feature.basic.service.CompanySpecification.companyTypeLike;
import static tutorials4j.feature.basic.service.CompanySpecification.nameLike;
import static tutorials4j.feature.basic.service.CompanySpecification.shortNameLike;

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
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyQuery extends BaseQuery<CompanyEntity> {
  private String name;
  private String shortName;
  private String companyType;

  /** 将当前查询字段组装为 JPA 查询条件。 */
  @Override
  protected void addSpec() {
    addSpec(nameLike(name)).addSpec(shortNameLike(shortName)).addSpec(companyTypeLike(companyType));
  }
}
