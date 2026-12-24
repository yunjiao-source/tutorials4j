package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.ClientSpecification.clientIdEqual;
import static tutorials4j.feature.upms.service.ClientSpecification.clientNameLike;
import static tutorials4j.feature.upms.service.ClientSpecification.enabledEqual;
import static tutorials4j.feature.upms.service.ClientSpecification.isAutoConfirmEqual;
import static tutorials4j.feature.upms.service.ClientSpecification.isNewRefreshEqual;
import static tutorials4j.feature.upms.service.ClientSpecification.reservedEqual;
import static tutorials4j.feature.upms.service.ClientSpecification.subjectIdEqual;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.upms.entity.ClientEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 客户端查询条件，封装客户端标识、名称、主体标识及各项开关状态等筛选字段。
 *
 * @author YunJiao Yang
 */
@Schema(description = "客户端查询条件，封装客户端标识、名称、主体标识及新增刷新令牌、自动确认、启用、保留等筛选字段；所有有效条件通过 AND 组合，字符串条件为空白时忽略。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientQuery extends BaseQuery<ClientEntity> {
  @Schema(description = "客户端标识，精确匹配；空白时忽略", example = "demo-client")
  private String clientId;

  @Schema(description = "客户端名称，包含匹配（两侧自动补 %）；空白时忽略", example = "示例")
  private String clientName;

  @Schema(description = "应用主体标识，精确匹配；空白时忽略", example = "1850000000000000000")
  private String subjectId;

  @Schema(description = "是否在刷新 Access-Token 时生成新的 Refresh-Token，精确匹配", example = "yes")
  private YesNoEnum isNewRefresh;

  @Schema(description = "是否允许自动确认授权，精确匹配", example = "no")
  private YesNoEnum isAutoConfirm;

  @Schema(description = "启用状态，精确匹配", example = "yes")
  private YesNoEnum enabled;

  @Schema(description = "数据保留标记，精确匹配", example = "no")
  private YesNoEnum reserved;

  /** 根据当前查询字段构建客户端筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(clientNameLike(clientName))
        .addSpec(clientIdEqual(clientId))
        .addSpec(subjectIdEqual(subjectId))
        .addSpec(isNewRefreshEqual(isNewRefresh))
        .addSpec(isAutoConfirmEqual(isAutoConfirm))
        .addSpec(enabledEqual(enabled))
        .addSpec(reservedEqual(reserved));
  }
}
