package tutorials4j.feature.upms.service;

import static tutorials4j.feature.upms.service.MenuSpecification.allRoot;
import static tutorials4j.feature.upms.service.MenuSpecification.enabledEqual;
import static tutorials4j.feature.upms.service.MenuSpecification.idEqual;
import static tutorials4j.feature.upms.service.MenuSpecification.nameEqual;
import static tutorials4j.feature.upms.service.MenuSpecification.nameLike;
import static tutorials4j.feature.upms.service.MenuSpecification.parentIdEqual;
import static tutorials4j.feature.upms.service.MenuSpecification.pathEqual;
import static tutorials4j.feature.upms.service.MenuSpecification.pathLike;
import static tutorials4j.feature.upms.service.MenuSpecification.titleLike;
import static tutorials4j.feature.upms.service.MenuSpecification.typeIn;
import static tutorials4j.feature.upms.service.MenuSpecification.typeNotIn;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tutorials4j.feature.upms.entity.MenuEntity;
import tutorials4j.feature.upms.entity.MenuType;
import tutorials4j.toolkit.core.model.YesNoEnum;
import tutorials4j.toolkit.data.hibernate.domain.BaseQuery;

/**
 * 菜单查询条件，封装菜单标识、父级、名称、路径、标题、启用状态及类型等筛选字段。
 *
 * @author YunJiao Yang
 */
@Schema(description = "菜单查询条件，封装菜单标识、父级、名称、路径、标题、启用状态及类型等筛选字段；所有有效条件通过 AND 组合，字符串条件为空白时忽略。")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuQuery extends BaseQuery<MenuEntity> {
  @Schema(description = "菜单主键，精确匹配；空白时忽略", example = "1850000000000000000")
  private String id;

  @Schema(description = "为 yes 时仅查询根菜单（parent 为 null）；为 no 或空时不限制", example = "yes")
  private YesNoEnum allRoot;

  @Schema(description = "父级菜单标识，精确匹配；空白时忽略", example = "10000")
  private String parentId;

  @Schema(description = "菜单名称，精确匹配；空白时忽略", example = "SystemMenu")
  private String name;

  @Schema(description = "路由路径，精确匹配；空白时忽略", example = "/system/menu")
  private String path;

  @Schema(description = "菜单名称，包含匹配（两侧自动补 %）；空白时忽略", example = "Menu")
  private String nameLike;

  @Schema(description = "路由路径，包含匹配（两侧自动补 %）；空白时忽略", example = "/system")
  private String pathLike;

  @Schema(description = "菜单标题，包含匹配（两侧自动补 %）；空白时忽略", example = "菜单")
  private String titleLike;

  @Schema(description = "启用状态，精确匹配", example = "yes")
  private YesNoEnum enabled;

  @Schema(description = "菜单类型集合，匹配类型属于集合的菜单；为空时不限制", example = "menu,catalog")
  private Set<MenuType> typesIn;

  @Schema(description = "菜单类型集合，匹配类型不属于集合的菜单；为空时不限制", example = "button")
  private Set<MenuType> typesNotIn;

  /** 根据当前查询字段构建菜单筛选条件。 */
  @Override
  protected void addSpec() {
    addSpec(idEqual(id))
        .addSpec(parentIdEqual(parentId))
        .addSpec(YesNoEnum.isTrue(allRoot), allRoot())
        .addSpec(nameEqual(name))
        .addSpec(pathEqual(path))
        .addSpec(nameLike(nameLike))
        .addSpec(pathLike(pathLike))
        .addSpec(titleLike(titleLike))
        .addSpec(enabledEqual(enabled))
        .addSpec(typeIn(typesIn))
        .addSpec(typeNotIn(typesNotIn));
  }
}
