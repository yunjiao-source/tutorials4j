package tutorials4j.feature.basic.model;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import lombok.Data;

/**
 * 字典数据创建或更新参数。
 *
 * @author Yun Jiao
 */
@Data
public class DictDataDTO {
  /** 父级字典数据标识 */
  private String parentId;

  /** 数据名称 */
  @NotBlank(message = "名称是必须的")
  private String name;

  /** 数据编码 */
  @NotBlank(message = "代码是必须的")
  private String code;

  /** 数据描述 */
  private String description;

  /** 排序值 */
  private Integer ordered;

  /** 所属字典类型标识 */
  @NotBlank(message = "字典类型是必须的")
  private String dictTypeId;

  /** 扩展 JSON 数据 */
  private Map<String, String> jsonData;
}
