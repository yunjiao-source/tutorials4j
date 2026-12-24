package tutorials4j.feature.basic.model;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.basic.entity.DictDataEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典数据视图对象，用于返回字典数据，并支持转换为树形结构。
 *
 * @author Yun Jiao
 */
@Schema(description = "字典数据视图对象，包含字典数据信息与派生字段，并支持转换为树形结构。")
@Getter
@Setter
@ToString(callSuper = true)
public class DictDataVO extends BasicVO {

  /** 父级字典数据标识 */
  @Schema(description = "父级字典数据标识，空表示根节点", example = "1000")
  private String parentId;

  /** 数据名称 */
  @Schema(description = "数据名称", example = "男")
  private String name;

  /** 数据编码 */
  @Schema(description = "数据编码", example = "male")
  private String code;

  /** 数据描述 */
  @Schema(description = "数据描述", example = "性别为男")
  private String description;

  /** 排序值 */
  @Schema(description = "排序值", example = "1")
  private Integer ordered;

  /** 所属字典类型标识 */
  @Schema(description = "所属字典类型标识", example = "2001")
  private String dictTypeId;

  /** 扩展 JSON 数据 */
  @Schema(description = "扩展 JSON 数据，键和值均为字符串", example = "{\"color\":\"blue\"}")
  private Map<String, String> jsonData;

  /** 所属字典类型 */
  @Schema(description = "所属字典类型；仅通过 DictDataVO.withDictType 转换时填充（如分页查询），其他接口返回时可能为 null")
  private DictTypeVO dictType;

  /** 展示标签，格式为名称[编码] */
  @Schema(description = "展示标签，格式为 名称[编码]，由 DictDataVO.of 方法生成", example = "男[male]")
  private String label;

  /** 提交值，取数据编码 */
  @Schema(description = "提交值，取数据编码，由 DictDataVO.of 方法生成", example = "male")
  private String value;

  /** 是否禁用，启用状态为否时禁用 */
  @Schema(
      description = "是否禁用；当前实现取 YesNoEnum.isTrue(enabled)，即 enabled=yes 时值为 true",
      example = "false")
  private boolean disabled;

  /** 完整名称 */
  @Column
  @Schema(description = "完整名称，由父级完整名称与当前名称以 / 拼接，无父级时为当前名称", example = "性别/男")
  private String fullName;

  /**
   * 将字典数据实体转换为字典数据视图对象，并补充展示标签、提交值与禁用状态。
   *
   * @param entity 字典数据实体
   * @return 字典数据视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static DictDataVO of(DictDataEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    DictDataVO vo = new DictDataVO();
    BeanUtils.copyProperties(entity, vo);
    vo.setLabel(entity.getName() + "[" + entity.getCode() + "]");
    vo.setValue(entity.getCode());
    vo.setDisabled(YesNoEnum.isTrue(entity.getEnabled()));
    return vo;
  }

  /**
   * 将字典数据实体列表转换为字典数据视图对象列表。
   *
   * @param entities 字典数据实体列表
   * @return 字典数据视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<DictDataVO> of(List<DictDataEntity> entities) {
    Assert.notNull(entities, "entities must not be null");

    return entities.stream().map(DictDataVO::of).toList();
  }

  /**
   * 将字典数据视图列表构建为树形结构。
   *
   * @param dictDataVOS 字典数据视图列表
   * @param rootId 根节点标识
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code dictDataVOS} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<DictDataVO> dictDataVOS, String rootId) {
    Assert.notNull(dictDataVOS, "dictDataVOS must not be null");

    return TreeUtil.build(
        dictDataVOS,
        rootId,
        (dictData, tree) -> {
          tree.setId(dictData.getId());
          tree.setParentId(dictData.getParentId());
          tree.setName(dictData.getName());
          if (dictData.getOrdered() != null) {
            tree.setWeight(dictData.getOrdered());
          }

          tree.putExtra("label", dictData.getLabel());
          tree.putExtra("value", dictData.getValue());
          tree.putExtra("fullName", dictData.getFullName());
          tree.putExtra("disabled", dictData.isDisabled());
          tree.putExtra("code", dictData.getCode());
          tree.putExtra("description", dictData.getDescription());
          tree.putExtra("dictTypeId", dictData.getDictTypeId());
          tree.putExtra("jsonData", dictData.getJsonData());
          tree.putExtra("dictType", dictData.getDictType());
        });
  }

  /**
   * 将字典数据视图列表构建为树形结构。
   *
   * @param dictDataVOS 字典数据视图列表
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code dictDataVOS} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<DictDataVO> dictDataVOS) {
    return toTree(dictDataVOS, null);
  }

  /**
   * 将字典数据实体转换为包含所属字典类型信息的视图对象。
   *
   * @param dictDataEntity 字典数据实体
   * @return 字典数据视图对象
   * @throws IllegalArgumentException 当 {@code dictDataEntity} 为 {@code null} 时抛出
   */
  public static DictDataVO withDictType(DictDataEntity dictDataEntity) {
    DictDataVO dictDataVO = of(dictDataEntity);
    if (dictDataEntity.getDictType() != null) {
      dictDataVO.setDictType(DictTypeVO.of(dictDataEntity.getDictType()));
    }
    return dictDataVO;
  }
}
