package tutorials4j.feature.upms.model;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.Getter;

/**
 * OIDC 默认授权范围枚举，定义授权范围名称、描述以及是否为默认范围。
 *
 * @author YunJiao Yang
 */
@Getter
public enum DefaultScopes {
  /** OpenID 身份标识（默认范围） */
  openid("默认", true),
  /** UnionID 用户唯一标识（默认范围） */
  unionid("默认", true),
  /** 个人资料信息，包括姓名、账户、邮箱等 */
  profile("个人资料信息, 包括：姓名，账户，邮箱等", false),
  /** 电子邮件地址 */
  email("电子邮件地址", false),
  /** 地址信息 */
  address("地址信息", false),
  /** 手机号码 */
  phone("手机号码", false),
  /** 角色 */
  role("角色", false),
  /** 离线访问 */
  offline_access("离线访问", false);

  /** 是否为默认范围 */
  private final boolean isDefault;

  /** 授权范围描述 */
  private final String description;

  /** 非默认范围按小写名称建立的索引缓存 */
  private static Map<String, DefaultScopes> BY_NAME;

  /**
   * 构造授权范围。
   *
   * @param description 授权范围描述
   * @param isDefault 是否为默认范围
   */
  DefaultScopes(String description, boolean isDefault) {
    this.description = description;
    this.isDefault = isDefault;
  }

  /** 延迟初始化非默认范围的名称索引缓存。 */
  private static synchronized void initByName() {
    if (BY_NAME == null) {
      BY_NAME =
          Arrays.stream(values())
              .filter(Predicate.not(DefaultScopes::isDefault))
              .collect(Collectors.toMap(s -> s.name().toLowerCase(), s -> s, (a, b) -> a));
    }
  }

  /**
   * 获取所有授权范围名称。
   *
   * @return 按枚举声明顺序排列的授权范围名称列表
   */
  public static List<String> getAllScopes() {
    return Arrays.stream(values()).map(DefaultScopes::name).collect(Collectors.toList());
  }

  /**
   * 将授权范围名称映射为授权范围名称与描述的映射，忽略 {@code null} 及未知范围。
   *
   * @param scopes 授权范围名称集合，可为 {@code null}
   * @return 按输入顺序排列的授权范围名称与描述映射；入参为 {@code null} 或空集合时返回空映射
   */
  public static Map<String, String> getScopeNames(Collection<String> scopes) {
    var scopeNames = new LinkedHashMap<String, String>();

    if (scopes == null || scopes.isEmpty()) {
      return scopeNames;
    }

    if (BY_NAME == null) {
      initByName();
    }

    for (String scope : scopes) {
      if (scope == null) {
        continue;
      }

      DefaultScopes matched = BY_NAME.get(scope.toLowerCase());
      if (matched != null) {
        scopeNames.put(matched.name(), matched.description);
      }
    }

    return scopeNames;
  }
}
