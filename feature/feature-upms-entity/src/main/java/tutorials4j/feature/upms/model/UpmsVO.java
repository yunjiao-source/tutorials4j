package tutorials4j.feature.upms.model;

import lombok.Getter;
import lombok.Setter;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.domain.BaseVO;

/**
 * UPMS 视图对象基类，为菜单、组织、角色与权限等视图对象提供启用状态与保留标记。
 *
 * @author Yun Jiao
 */
@Getter
@Setter
public class UpmsVO extends BaseVO<String> {
  /** 启用状态 */
  private YesNoEnum enabled;

  /** 数据保留标记 */
  private YesNoEnum reserved;
}
