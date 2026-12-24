package tutorials4j.feature.basic.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import lombok.Data;

/**
 * 字典数据创建或更新参数。
 *
 * @author Yun Jiao
 */
@Schema(description = "字典数据创建或更新参数。")
@Data
public class DictDataDTO {
  /** 父级字典数据标识 */
  @Schema(description = "父级字典数据标识，空表示根节点；创建时若非空会按该标识查询并关联父节点，更新时不会重新关联", example = "1000")
  private String parentId;

  /** 数据名称 */
  @NotBlank(message = "名称是必须的")
  @Schema(description = "数据名称，必填", example = "男", requiredMode = Schema.RequiredMode.REQUIRED)
  private String name;

  /** 数据编码 */
  @NotBlank(message = "代码是必须的")
  @Schema(
      description = "数据编码，必填；同一字典类型下唯一",
      example = "male",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String code;

  /** 数据描述 */
  @Schema(description = "数据描述", example = "性别为男")
  private String description;

  /** 排序值 */
  @Schema(description = "排序值", example = "1")
  private Integer ordered;

  /** 所属字典类型标识 */
  @NotBlank(message = "字典类型是必须的")
  @Schema(
      description = "所属字典类型标识，必填",
      example = "2001",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String dictTypeId;

  /** 扩展 JSON 数据 */
  @Schema(description = "扩展 JSON 数据，键和值均为字符串", example = "{\"color\":\"blue\"}")
  private Map<String, String> jsonData;
}
