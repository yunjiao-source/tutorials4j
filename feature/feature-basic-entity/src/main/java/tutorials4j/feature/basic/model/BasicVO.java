package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.domain.BaseVO;

/**
 * 基础视图对象，承载数据实体的保留标记与启用状态。
 *
 * @author Yun Jiao
 */
@Schema(description = "基础视图对象，承载数据实体的保留标记与启用状态，供各基础功能视图继承。")
@Getter
@Setter
@ToString(callSuper = true)
public class BasicVO extends BaseVO<String> {
  /** 数据保留标记 */
  @Schema(description = "数据保留标记，取值 no/yes；为 yes 时删除数据会被拒绝", example = "no")
  private YesNoEnum reserved;

  /** 启用状态 */
  @Schema(description = "启用状态，取值 yes/no", example = "yes")
  private YesNoEnum enabled;
}
