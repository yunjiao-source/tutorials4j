package tutorials4j.toolkit.satoken.util;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.oauth2.SaOAuth2Manager;
import cn.dev33.satoken.oauth2.data.model.AccessTokenModel;
import cn.dev33.satoken.oauth2.template.SaOAuth2Util;
import cn.dev33.satoken.stp.StpUtil;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import tutorials4j.toolkit.core.constant.DefaultConsts;
import tutorials4j.toolkit.core.exception.UnauthorizedException;
import tutorials4j.toolkit.core.model.UserModel;

/**
 * Sa-Token 工具类，提供登录 ID、会话信息、记住我参数、权限与角色以及 OAuth2 访问令牌等 常用读取方法。
 *
 * @author YunJiao Yang
 */
public interface SaTokenToolkitUtils {
  /** 禁止访问 URL 鉴权策略名称 */
  String BLOCK_URLS_AUTH_STRATEGY = "blockUrls";

  /** 登录校验鉴权策略名称 */
  String CHECK_LOGIN_AUTH_STRATEGY = "checkLogin";

  /** 鉴权日志记录策略名称 */
  String LOGGING_AUTH_STRATEGY = "logging";

  /** Same-Token 校验策略名称 */
  String SAME_TOKEN_AUTH_STRATEGY = "sameToken";

  /** 白名单 URL 放行策略名称 */
  String WHITE_URL_AUTH_STRATEGY = "whiteUrls";

  /** CORS 响应头策略名称 */
  String CORS_AUTH_STRATEGY = "cors";

  /** OPTIONS 请求放行策略名称 */
  String OPTIONS_METHOD_AUTH_STRATEGY = "optionsMethod";

  /** 登录校验参数函数名称 */
  String CHECK_LOGIN_PARAM_FUNCTION = "checkLogin";

  /**
   * 返回默认启用的鉴权策略名称列表。
   *
   * @return 鉴权策略名称列表
   */
  static List<String> getAllAuthStrategies() {
    return List.of(
        SaTokenToolkitUtils.LOGGING_AUTH_STRATEGY,
        SaTokenToolkitUtils.BLOCK_URLS_AUTH_STRATEGY,
        SaTokenToolkitUtils.WHITE_URL_AUTH_STRATEGY,
        SaTokenToolkitUtils.CHECK_LOGIN_AUTH_STRATEGY);
  }

  /**
   * 返回默认启用的前置鉴权策略名称列表。
   *
   * @return 前置鉴权策略名称列表
   */
  static List<String> getAllBeforeAuthStrategies() {
    return List.of(
        SaTokenToolkitUtils.CORS_AUTH_STRATEGY, SaTokenToolkitUtils.OPTIONS_METHOD_AUTH_STRATEGY);
  }

  /**
   * 返回默认启用的参数函数名称列表。
   *
   * @return 参数函数名称列表
   */
  static List<String> getAllParamFunctions() {
    return List.of(SaTokenToolkitUtils.CHECK_LOGIN_PARAM_FUNCTION);
  }

  /**
   * 获取当前登录 ID，并转换为指定类型。
   *
   * @param clazz 期望的登录 ID 类型
   * @param <T> 登录 ID 类型
   * @return 当前登录 ID
   * @throws UnauthorizedException 当前请求未登录时抛出
   */
  static <T> T getLoginId(Class<T> clazz) {
    var o = StpUtil.getLoginId();

    if (o == null) {
      throw new UnauthorizedException();
    }
    // 如果类型已经匹配，直接返回
    if (clazz.isInstance(o)) {
      return clazz.cast(o);
    }
    // 否则进行类型转换（例如 String -> Long/Integer）
    var str = o.toString();
    if (clazz == String.class) {
      return clazz.cast(str);
    }
    if (clazz == Long.class) {
      return clazz.cast(Long.valueOf(str));
    }
    if (clazz == Integer.class) {
      return clazz.cast(Integer.valueOf(str));
    }
    // 兜底：尝试直接强转
    return clazz.cast(o);
  }

  /**
   * 获取当前登录 ID 的字符串形式。
   *
   * @return 当前登录 ID 字符串
   */
  static String getLoginIdStr() {
    return getLoginId(String.class);
  }

  /**
   * 从指定登录 ID 的 Sa-Token 会话中读取属性，并转换为指定类型。
   *
   * @param loginId 登录 ID
   * @param name 会话属性名称
   * @param clazz 期望的属性类型
   * @param <T> 属性类型
   * @return 会话属性值，不存在时返回 null
   * @throws ClassCastException 属性实际类型与期望类型不一致时抛出
   */
  static <T> T getFromSession(Object loginId, String name, Class<T> clazz) {
    var o = StpUtil.getSessionByLoginId(loginId).get(name);

    if (o == null) {
      return null;
    }

    if (clazz.isInstance(o)) {
      return clazz.cast(o);
    }

    throw new ClassCastException(
        "session 属性 ["
            + name
            + "] 类型不匹配, 期望: "
            + clazz.getName()
            + ", 实际: "
            + o.getClass().getName());
  }

  /**
   * 从当前登录用户的会话中读取用户信息。
   *
   * @return 用户信息，不存在时返回 null
   */
  static UserModel getUserFromSession() {
    Object loginId = StpUtil.getLoginId();
    return getFromSession(loginId, DefaultConsts.SESSION_NAME_USER_INFO, UserModel.class);
  }

  /**
   * 从指定登录 ID 的会话中读取用户信息。
   *
   * @param loginId 登录 ID
   * @return 用户信息，不存在时返回 null
   */
  static UserModel getUserFromSession(Object loginId) {
    return getFromSession(loginId, DefaultConsts.SESSION_NAME_USER_INFO, UserModel.class);
  }

  /**
   * 从请求参数或请求头中读取“记住我”标记。
   *
   * @return 记住我标记为 true 时返回 true，否则返回 false
   */
  static boolean extractRememberMe() {
    var saRequest = SaHolder.getRequest();
    var value = saRequest.getParam(DefaultConsts.REMEMBER_ME);
    if (StringUtils.isNotBlank(value)) {
      return Boolean.parseBoolean(value.trim());
    }

    value = saRequest.getHeader(DefaultConsts.REMEMBER_ME);
    if (StringUtils.isNotBlank(value)) {
      return Boolean.parseBoolean(value.trim());
    }

    return false;
  }

  /**
   * 获取当前登录用户的权限码列表，未登录时返回空列表。
   *
   * @return 权限码列表
   */
  static List<String> getPermissionList() {
    String loginId = StpUtil.getLoginId("");
    if (StringUtils.isNotBlank(loginId)) {
      return getPermissionList(loginId);
    }

    return new ArrayList<>(0);
  }

  /**
   * 获取指定登录 ID 的权限码列表。
   *
   * @param loginId 登录 ID
   * @return 权限码列表
   */
  static List<String> getPermissionList(String loginId) {
    return StpUtil.getPermissionList(loginId);
  }

  /**
   * 获取当前登录用户的角色列表，未登录时返回空列表。
   *
   * @return 角色列表
   */
  static List<String> getRoleList() {
    String loginId = StpUtil.getLoginId("");
    if (StringUtils.isNotBlank(loginId)) {
      return getRoleList(loginId);
    }

    return new ArrayList<>(0);
  }

  /**
   * 获取指定登录 ID 的角色列表。
   *
   * @param loginId 登录 ID
   * @return 角色列表
   */
  static List<String> getRoleList(String loginId) {
    return StpUtil.getRoleList(loginId);
  }

  /**
   * 获取当前登录用户的 Spring Security 权限集合，未登录时返回空列表。
   *
   * @return 权限集合
   */
  static List<GrantedAuthority> getGrantedAuthorityList() {
    String loginId = StpUtil.getLoginId("");
    if (StringUtils.isNotBlank(loginId)) {
      return getGrantedAuthorityList(loginId);
    }

    return new ArrayList<>(0);
  }

  /**
   * 获取指定登录 ID 的 Spring Security 权限集合，角色带角色前缀，权限码原样加入。
   *
   * @param loginId 登录 ID
   * @return 权限集合
   */
  static List<GrantedAuthority> getGrantedAuthorityList(String loginId) {
    List<GrantedAuthority> grantedAuthorityList = new ArrayList<>();

    getRoleList(loginId)
        .forEach(
            code -> {
              GrantedAuthority grantedAuthority =
                  new SimpleGrantedAuthority(DefaultConsts.ROLE_PREFIX + code);
              grantedAuthorityList.add(grantedAuthority);
            });

    getPermissionList(loginId)
        .forEach(
            code -> {
              GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(code);
              grantedAuthorityList.add(grantedAuthority);
            });

    return grantedAuthorityList;
  }

  /** Sa-Token OAuth2 访问令牌相关工具方法。 */
  interface OAuth2 {
    /**
     * 从当前请求中读取访问令牌。
     *
     * @return 访问令牌
     */
    static String getAccessToken() {
      return SaOAuth2Manager.getDataResolver().readAccessToken(SaHolder.getRequest());
    }

    /**
     * 根据访问令牌获取登录 ID。
     *
     * @param accessToken 访问令牌
     * @return 登录 ID
     */
    static Object getLoginIdByAccessToken(String accessToken) {
      return SaOAuth2Util.getLoginIdByAccessToken(accessToken);
    }

    /**
     * 根据访问令牌获取访问令牌模型。
     *
     * @param accessToken 访问令牌
     * @return 访问令牌模型
     */
    static AccessTokenModel getAccessToken(String accessToken) {
      return SaOAuth2Util.getAccessToken(accessToken);
    }
  }
}
