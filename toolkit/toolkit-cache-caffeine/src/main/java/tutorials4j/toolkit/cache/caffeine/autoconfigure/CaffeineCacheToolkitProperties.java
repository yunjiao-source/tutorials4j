package tutorials4j.toolkit.cache.caffeine.autoconfigure;

import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * Caffeine 缓存工具包配置属性，包含默认配置及各命名缓存的独立配置。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_CACHE_CAFFEINE)
public class CaffeineCacheToolkitProperties extends NamedCacheOptions {
  /** 是否允许缓存空值，默认允许。 */
  private boolean cacheNullValues = true;

  /** 各命名缓存的独立配置，键为缓存名称。 */
  private Map<String, NamedCacheOptions> caches = new HashMap<>();
}
