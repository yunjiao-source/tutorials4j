package tutorials4j.toolkit.cache.redis.autoconfigure;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * Redis 缓存工具包配置属性，包含默认配置、模板键前缀及各命名缓存的独立配置。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_CACHE_REDIS)
public class RedisCacheToolkitProperties extends NamedCacheOptions {
  /** 模板键的统一前缀，默认 {@code template:}。 */
  private String templateKeyPrefix = "template:";

  /** 是否启用缓存统计信息，默认不启用。 */
  private boolean enableStatistics = false;

  /** 缓存相关键的分隔符，默认 {@code -}。 */
  private String separator = "-";

  /** 各命名缓存的独立配置，键为缓存名称。 */
  private Map<String, NamedCacheOptions> caches = new HashMap<>();
}
