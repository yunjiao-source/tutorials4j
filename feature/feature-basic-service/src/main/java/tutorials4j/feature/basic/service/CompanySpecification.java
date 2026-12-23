package tutorials4j.feature.basic.service;

import static tutorials4j.toolkit.data.util.JPAUtils.like;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import tutorials4j.feature.basic.entity.CompanyEntity;

/**
 * 公司实体 JPA 查询条件构造工具，提供按名称、简称和公司类型模糊匹配的条件。
 *
 * @author Yun Jiao
 */
public class CompanySpecification {

  /**
   * 构造按公司名称模糊匹配的查询条件。
   *
   * @param name 公司名称关键字，为空白时该条件不生效
   * @return 名称模糊匹配条件
   */
  public static Specification<CompanyEntity> nameLike(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null : cb.like(root.get("name"), like(name));
  }

  /**
   * 构造按公司简称模糊匹配的查询条件。
   *
   * @param shortName 公司简称关键字，为空白时该条件不生效
   * @return 简称模糊匹配条件
   */
  public static Specification<CompanyEntity> shortNameLike(String shortName) {
    return (root, query, cb) ->
        StringUtils.isBlank(shortName) ? null : cb.like(root.get("shortName"), like(shortName));
  }

  /**
   * 构造按公司类型模糊匹配的查询条件。
   *
   * @param companyType 公司类型关键字，为空白时该条件不生效
   * @return 公司类型模糊匹配条件
   */
  public static Specification<CompanyEntity> companyTypeLike(String companyType) {
    return (root, query, cb) ->
        StringUtils.isBlank(companyType)
            ? null
            : cb.like(root.get("companyType"), like(companyType));
  }
}
