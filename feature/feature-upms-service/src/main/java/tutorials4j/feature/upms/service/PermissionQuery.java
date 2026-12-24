package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.PermissionSpecification.codeEqual;
import static tutorials4j.feature.upms.service.PermissionSpecification.codeLike;
import static tutorials4j.feature.upms.service.PermissionSpecification.descriptionLike;
import static tutorials4j.feature.upms.service.PermissionSpecification.enabledEqual;
import static tutorials4j.feature.upms.service.PermissionSpecification.nameLike;
import static tutorials4j.feature.upms.service.PermissionSpecification.reservedEqual;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import tutorials4j.feature.upms.entity.PermissionEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 权限查询条件，封装关键字、编码、名称、描述、启用状态及保留标识等筛选字段。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "权限查询条件，封装关键字、编码、名称、描述、启用状态及保留标识等筛选字段；各条件以 AND 组合，字段为空时不参与筛选。")
public class PermissionQuery extends BaseQuery<PermissionEntity> {
  @Schema(description = "关键字；非空白时对权限编码、名称、描述做模糊匹配（三者 OR），空白时不生效", example = "user")
  private String keyword;

  @Schema(description = "权限编码精确匹配", example = "system:user:read")
  private String code;

  @Schema(description = "权限名称模糊匹配（包含匹配）", example = "用户")
  private String name;

  @Schema(description = "权限描述；当前实现未将该字段加入筛选条件，传入后不影响查询结果", example = "允许查看用户列表与详情")
  private String description;

  @Schema(description = "启用状态精确匹配，取值为 yes 或 no", example = "yes")
  private YesNoEnum enabled;

  @Schema(description = "数据保留标记精确匹配，取值为 yes 或 no", example = "no")
  private YesNoEnum reserved;

  /** 根据当前查询字段构建权限筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(
            StringUtils.isNotBlank(keyword),
            codeLike(keyword).or(nameLike(keyword).or(descriptionLike(keyword))))
        .addSpec(codeEqual(code))
        .addSpec(nameLike(name))
        .addSpec(enabledEqual(enabled))
        .addSpec(reservedEqual(reserved));
  }
}
