package tutorials4j.feature.upms.entity;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 组织机构分类，区分公司与其下属部门。
 *
 * @author Yun Jiao
 */
@Schema(description = "组织机构分类：company-公司、department-部门")
public enum OrganizeCategory {
  /** 公司 */
  @Schema(description = "公司")
  company,
  /** 部门 */
  @Schema(description = "部门")
  department
}
