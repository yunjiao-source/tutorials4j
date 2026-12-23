package tutorials4j.feature.upms.component;

import static tutorials4j.feature.upms.UpmsFeatureConsts.CACHE_LOGIN_FAIL_COUNTER;

import org.springframework.stereotype.Component;
import tutorials4j.feature.core.properties.UpmsFeatureProperties;
import tutorials4j.toolkit.cache.CacheType;
import tutorials4j.toolkit.cache.template.AbstractCounterCacheTemplate;

/**
 * 登录失败计数器组件，基于 Redis 缓存统计登录失败次数并判断是否达到上限。
 *
 * @author YunJiao Yang
 */
@Component
public class LoginCounterComponent extends AbstractCounterCacheTemplate<String> {
  /** 默认最大登录失败次数 */
  public static final int DEFAULT_MAX_LOGIN_FAIL_COUNT = 5;

  private final UpmsFeatureProperties properties;

  /**
   * 创建登录失败计数器组件。
   *
   * @param properties UPMS 功能配置属性
   */
  public LoginCounterComponent(UpmsFeatureProperties properties) {
    super(CACHE_LOGIN_FAIL_COUNTER, CacheType.redis);
    this.properties = properties;
  }

  /**
   * 判断指定键的登录失败次数是否已达到上限，上限取配置值，未配置时使用 {@link #DEFAULT_MAX_LOGIN_FAIL_COUNT}。
   *
   * @param key 缓存键，通常为用户名
   * @return 达到或超过上限时返回 {@code true}，否则返回 {@code false}
   */
  public boolean check(String key) {
    long maxTimes = DEFAULT_MAX_LOGIN_FAIL_COUNT;
    if (properties.getMaxLoginFailCount() != null && properties.getMaxLoginFailCount() > 0) {
      maxTimes = properties.getMaxLoginFailCount();
    }

    return super.check(key, maxTimes);
  }
}
