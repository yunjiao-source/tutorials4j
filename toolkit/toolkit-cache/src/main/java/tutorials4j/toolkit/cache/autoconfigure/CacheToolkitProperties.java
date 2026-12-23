package tutorials4j.toolkit.cache.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.cache.CacheType;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * 缓存工具包配置属性，绑定 {@code toolkit.cache} 前缀下的配置。
 *
 * @author YunJiao Yang
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_CACHE)
public class CacheToolkitProperties {
  /** 缓存类型，默认使用 Redis。 */
  private CacheType type = CacheType.redis;
}
