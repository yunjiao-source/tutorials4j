package tutorials4j.feature.basic.model;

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
@Getter
@Setter
@ToString(callSuper = true)
public class BasicVO extends BaseVO<String> {
  /** 数据保留标记 */
  private YesNoEnum reserved;

  /** 启用状态 */
  private YesNoEnum enabled;
}
