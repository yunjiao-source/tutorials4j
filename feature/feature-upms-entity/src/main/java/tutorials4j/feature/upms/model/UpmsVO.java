package tutorials4j.feature.upms.model;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "UPMS 视图对象基类，为菜单、组织、角色与权限等视图对象提供启用状态与保留标记。")
public class UpmsVO extends BaseVO<String> {
  /** 启用状态 */
  @Schema(description = "启用状态，取值为 yes 或 no；持久化时默认 yes", example = "yes")
  private YesNoEnum enabled;

  /** 数据保留标记 */
  @Schema(description = "数据保留标记，取值为 yes 或 no；持久化时默认 no，保留数据不可删除", example = "no")
  private YesNoEnum reserved;
}
