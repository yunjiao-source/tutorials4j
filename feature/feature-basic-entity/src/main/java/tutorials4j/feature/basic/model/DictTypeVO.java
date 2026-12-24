package tutorials4j.feature.basic.model;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.basic.entity.DictTypeEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 字典类型视图对象，用于返回字典类型信息，并支持转换为树形结构。
 *
 * @author Yun Jiao
 */
@Schema(description = "字典类型视图对象，包含字典类型信息及继承自 BasicVO 的保留标记、启用状态，并支持转换为树形结构。")
@Getter
@Setter
public class DictTypeVO extends BasicVO {
  /** 父级字典类型标识 */
  @Schema(description = "父级字典类型标识，空表示根节点", example = "2000")
  private String parentId;

  /** 字典类型名称 */
  @Schema(description = "字典类型名称", example = "性别")
  private String name;

  /** 字典类型编码 */
  @Schema(description = "字典类型编码", example = "gender")
  private String code;

  /** 字典类型描述 */
  @Schema(description = "字典类型描述", example = "性别字典")
  private String description;

  /** 排序值 */
  @Schema(description = "排序值", example = "1")
  private Integer ordered;

  /** 是否为树形字典类型 */
  @Schema(description = "是否为树形字典类型，取值 yes/no", example = "no")
  private YesNoEnum isTree;

  /** 完整名称 */
  @Schema(description = "完整名称，由父级完整名称与当前名称以 / 拼接，无父级时为当前名称", example = "基础字典/性别")
  private String fullName;

  /**
   * 将字典类型实体转换为字典类型视图对象。
   *
   * @param entity 字典类型实体
   * @return 字典类型视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static DictTypeVO of(DictTypeEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    DictTypeVO vo = new DictTypeVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将字典类型实体列表转换为字典类型视图对象列表。
   *
   * @param entities 字典类型实体列表
   * @return 字典类型视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<DictTypeVO> of(List<DictTypeEntity> entities) {
    Assert.notNull(entities, "entities must not be null");

    return entities.stream().map(DictTypeVO::of).toList();
  }

  /**
   * 将字典类型视图列表构建为树形结构。
   *
   * @param dictTypeVOS 字典类型视图列表
   * @param rootId 根节点标识
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code dictTypeVOS} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<DictTypeVO> dictTypeVOS, String rootId) {
    Assert.notNull(dictTypeVOS, "dictTypeVOS must not be null");

    return TreeUtil.build(
        dictTypeVOS,
        rootId,
        (dictType, tree) -> {
          tree.setId(dictType.getId());
          tree.setParentId(dictType.getParentId());
          tree.setName(dictType.getName());
          if (dictType.getOrdered() != null) {
            tree.setWeight(dictType.getOrdered());
          }

          tree.putExtra("isTree", dictType.getIsTree());
          tree.putExtra("code", dictType.getCode());
          tree.putExtra("fullName", dictType.getFullName());
          tree.putExtra("description", dictType.getDescription());
          tree.putExtra("label", dictType.getName());
          tree.putExtra("value", dictType.getCode());
        });
  }

  /**
   * 将字典类型视图列表构建为树形结构。
   *
   * @param dictTypeVOS 字典类型视图列表
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code dictTypeVOS} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<DictTypeVO> dictTypeVOS) {
    return toTree(dictTypeVOS, null);
  }
}
