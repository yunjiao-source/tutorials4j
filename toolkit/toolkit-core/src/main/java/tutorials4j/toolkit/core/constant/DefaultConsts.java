package tutorials4j.toolkit.core.constant;

import java.util.Arrays;
import java.util.List;

/**
 * 默认常量定义。
 *
 * <p>集中定义分页查询数量上限、认证标识、客户端 IP 请求头、会话名称与锁键前缀等常用常量。
 *
 * @author YunJiao Yang
 */
public interface DefaultConsts {
  /** JPA 查询返回的最大记录数 */
  int MAX_JPA_FIND_COUNT_BY_QUERY = 4000;

  /** “记住我”认证参数名 */
  String REMEMBER_ME = "remember-me";

  /** Bearer 令牌前缀 */
  String BEARER_TOKEN = "Bearer ";

  /** 用于获取客户端真实 IP 的请求头名称列表 */
  List<String> HTTP_HEADER_IP_LIST =
      Arrays.asList(
          "X-Forwarded-For",
          "X-Real-IP",
          "Proxy-Client-IP",
          "WL-Proxy-Client-IP",
          "HTTP_CLIENT_IP",
          "HTTP_X_FORWARDED_FOR");

  /** 登录用户 ID 请求头名称 */
  String HTTP_HEADER_LOGIN_ID = "X-Login-Id";

  /** 管理员角色名 */
  String ADMIN_NAME = "admin";

  /** 项目元信息目录 */
  String META_TUTORIALS4J_DIR = "META-INF/tutorials4j";

  /** 分布式锁 Redis 键前缀 */
  String LOCKABLE_REDIS_KEY_PREFIX = "lockable:";

  /** 会话中保存用户信息的键名 */
  String SESSION_NAME_USER_INFO = "userModel";

  /** Spring Security 角色前缀 */
  String ROLE_PREFIX = "ROLE_";
}
