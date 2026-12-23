package tutorials4j.toolkit.core.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import tutorials4j.toolkit.core.constant.DefaultConsts;

/**
 * Spring Security 上下文工具类。
 *
 * <p>提供获取当前登录账号、认证状态、权限与角色判断等静态方法， 未认证或上下文为空时返回空值或 {@code false}。
 *
 * @author YunJiao Yang
 */
public interface SecurityUtils {

  /**
   * 获取当前认证信息。
   *
   * @return 当前认证信息，未认证时为空 Optional
   */
  static Optional<Authentication> getAuthenticationOptional() {
    return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * 获取当前登录账号名称。
   *
   * @return 账号名称，未认证时为空 Optional
   */
  static Optional<String> getAccountOptional() {
    return getAuthenticationOptional().map(Authentication::getName);
  }

  /**
   * 获取当前登录账号名称，未认证时返回 null。
   *
   * @return 账号名称或 null
   */
  static String getAccount() {
    return getAccountOptional().orElse(null);
  }

  /**
   * 获取当前登录账号名称，未认证时返回空字符串。
   *
   * @return 账号名称或空字符串
   */
  static String getAccountEmptyIfNull() {
    return getAccountOptional().orElse("");
  }

  /**
   * 判断当前是否已通过认证（匿名认证视为未认证）。
   *
   * @return 已认证返回 true，否则返回 false
   */
  static boolean isAuthenticated() {
    return getAuthenticationOptional()
        .filter(Authentication::isAuthenticated)
        .filter(a -> !(a instanceof AnonymousAuthenticationToken))
        .isPresent();
  }

  /**
   * 获取当前用户拥有的权限集合。
   *
   * @return 权限集合，未认证时为空集合
   */
  static Collection<? extends GrantedAuthority> getAuthorities() {
    return getAuthenticationOptional()
        .map(Authentication::getAuthorities)
        .orElseGet(Collections::emptyList);
  }

  /**
   * 获取当前用户拥有的权限名称集合。
   *
   * @return 权限名称集合
   */
  static Set<String> getAuthorityNames() {
    return getAuthorities().stream()
        .filter(Objects::nonNull)
        .map(GrantedAuthority::getAuthority)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());
  }

  /**
   * 判断当前用户是否拥有指定权限。
   *
   * @param authority 权限名称
   * @return 拥有该权限返回 true，否则返回 false
   */
  static boolean hasAuthority(String authority) {
    return authority != null && getAuthorityNames().contains(authority);
  }

  /**
   * 判断当前用户是否拥有任意一个指定权限。
   *
   * @param authorities 权限名称数组
   * @return 拥有任意一个权限返回 true，否则返回 false
   */
  static boolean hasAnyAuthority(String... authorities) {
    if (authorities == null || authorities.length == 0) return false;
    Set<String> names = getAuthorityNames();
    for (String a : authorities) {
      if (a != null && names.contains(a)) return true;
    }
    return false;
  }

  /**
   * 判断当前用户是否同时拥有所有指定权限。
   *
   * @param authorities 权限名称数组
   * @return 全部拥有返回 true，否则返回 false
   */
  static boolean hasAllAuthorities(String... authorities) {
    if (authorities == null || authorities.length == 0) return false;
    Set<String> names = getAuthorityNames();
    for (String a : authorities) {
      if (a == null || !names.contains(a)) return false;
    }
    return true;
  }

  /**
   * 判断当前用户是否拥有指定角色，角色名未带 {@code ROLE_} 前缀时会自动补全。
   *
   * @param role 角色名
   * @return 拥有该角色返回 true，否则返回 false
   */
  static boolean hasRole(String role) {
    if (role == null || role.isBlank()) return false;
    return hasAuthority(
        role.startsWith(DefaultConsts.ROLE_PREFIX) ? role : DefaultConsts.ROLE_PREFIX + role);
  }

  /**
   * 判断当前用户是否拥有任意一个指定角色。
   *
   * @param roles 角色名数组
   * @return 拥有任意一个角色返回 true，否则返回 false
   */
  static boolean hasAnyRole(String... roles) {
    if (roles == null) return false;
    for (String r : roles) {
      if (hasRole(r)) return true;
    }
    return false;
  }

  /**
   * 判断当前用户是否为管理员。
   *
   * @return 是管理员返回 true，否则返回 false
   */
  static boolean isAdmin() {
    return hasRole(DefaultConsts.ADMIN_NAME);
  }

  /**
   * 判断当前用户是否不是管理员。
   *
   * @return 不是管理员返回 true，否则返回 false
   */
  static boolean isNotAdmin() {
    return !isAdmin();
  }
}
