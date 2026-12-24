package tutorials4j.feature.upms.model;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.BeanUtils;
import org.springframework.util.Assert;
import tutorials4j.feature.upms.entity.OrganizeCategory;
import tutorials4j.feature.upms.entity.OrganizeEntity;
import tutorials4j.toolkit.core.model.YesNoEnum;

/**
 * 组织视图对象，用于返回组织信息，并支持由实体转换、携带父级组织及构建树形结构。
 *
 * @author Yun Jiao
 */
@Schema(description = "组织视图对象，返回组织主键、父级、名称、简称、编码、排序值、分类、完整名称及直接父级组织；可由组织实体转换，并可作为树节点数据源。")
@Getter
@Setter
public class OrganizeVO extends UpmsVO {
  /** 父级组织标识 */
  @Schema(description = "父级组织标识；根组织为空", example = "1850000000000000000")
  private String parentId;

  /** 组织名称 */
  @Schema(description = "组织名称", example = "研发部")
  private String name;

  /** 组织简称 */
  @Schema(description = "组织简称", example = "研发")
  private String shortName;

  /** 组织编码 */
  @Schema(description = "组织编码", example = "RD")
  private String code;

  /** 排序值 */
  @Schema(description = "排序值", example = "1")
  private Integer ordered;

  /** 组织分类 */
  @Schema(description = "组织分类：company-公司、department-部门", example = "department")
  private OrganizeCategory category;

  /** 完整名称 */
  @Schema(description = "完整名称，由父级完整名称与当前名称以 / 拼接而成", example = "总公司/研发部")
  private String fullName;

  /** 父级组织 */
  @Schema(description = "直接父级组织；仅分页查询通过 withParent 填充，且不递归填充其父级")
  private OrganizeVO parent;

  /**
   * 将组织实体转换为组织视图对象。
   *
   * @param entity 组织实体
   * @return 组织视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static OrganizeVO of(OrganizeEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    OrganizeVO vo = new OrganizeVO();
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将组织实体集合转换为组织视图对象列表。
   *
   * @param entities 组织实体集合
   * @return 组织视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<OrganizeVO> of(Collection<OrganizeEntity> entities) {
    Assert.notNull(entities, "entity must not be null");

    return entities.stream().map(OrganizeVO::of).toList();
  }

  /**
   * 将组织实体转换为组织视图对象，并填充其父级组织。
   *
   * @param entity 组织实体
   * @return 包含父级组织的组织视图对象
   * @throws IllegalArgumentException 当 {@code entity} 为 {@code null} 时抛出
   */
  public static OrganizeVO withParent(OrganizeEntity entity) {
    Assert.notNull(entity, "entity must not be null");

    OrganizeVO vo = new OrganizeVO();
    if (entity.getParent() != null) {
      vo.setParent(of(entity.getParent()));
    }
    BeanUtils.copyProperties(entity, vo);
    return vo;
  }

  /**
   * 将组织实体集合转换为视图对象列表，并填充各自的父级组织。
   *
   * @param entities 组织实体集合
   * @return 包含父级组织的组织视图对象列表
   * @throws IllegalArgumentException 当 {@code entities} 为 {@code null} 时抛出
   */
  public static List<OrganizeVO> withParent(Collection<OrganizeEntity> entities) {
    Assert.notNull(entities, "entity must not be null");

    return entities.stream().map(OrganizeVO::withParent).toList();
  }

  /**
   * 将组织视图列表构建为树形结构。
   *
   * @param organizes 组织视图列表
   * @param rootId 根节点标识
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code organizes} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<OrganizeVO> organizes, String rootId) {
    Assert.notNull(organizes, "organizes must not be null");

    return TreeUtil.build(
        organizes,
        rootId,
        (organize, tree) -> {
          tree.setId(organize.getId());
          tree.setParentId(organize.getParentId());
          tree.setName(organize.getName());
          if (organize.getOrdered() != null) {
            tree.setWeight(organize.getOrdered());
          }

          tree.putExtra("disabled", YesNoEnum.isTrue(organize.getEnabled()));
          tree.putExtra("shortName", organize.getShortName());
          tree.putExtra("fullName", organize.getFullName());
          tree.putExtra("code", organize.getCode());
          tree.putExtra("ordered", organize.getOrdered());
          tree.putExtra("category", organize.getCategory());
        });
  }

  /**
   * 将组织视图列表构建为树形结构，根节点标识为 {@code null}。
   *
   * @param organizes 组织视图列表
   * @return 树形结构列表
   * @throws IllegalArgumentException 当 {@code organizes} 为 {@code null} 时抛出
   */
  public static List<Tree<String>> toTree(List<OrganizeVO> organizes) {
    return toTree(organizes, null);
  }
}
