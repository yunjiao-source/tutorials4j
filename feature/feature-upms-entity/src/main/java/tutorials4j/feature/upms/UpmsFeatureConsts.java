package tutorials4j.feature.upms;

/**
 * UPMS 功能模块常量，定义用户、客户端缓存及登录失败计数的缓存名称。
 *
 * @author YunJiao Yang
 */
public interface UpmsFeatureConsts {
  /** 用户缓存名称 */
  String CACHEABLE_USER = "upms-user";

  /** 客户端缓存名称 */
  String CACHEABLE_CLIENT = "upms-client";

  /** 登录失败计数器缓存名称 */
  String CACHE_LOGIN_FAIL_COUNTER = "upms-login-fail-counter";
}
