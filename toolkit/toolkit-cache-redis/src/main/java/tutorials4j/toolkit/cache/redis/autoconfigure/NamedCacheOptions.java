package tutorials4j.toolkit.cache.redis.autoconfigure;

import java.time.Duration;
import lombok.Data;

/**
 * 单个命名缓存的 Redis 配置项。
 *
 * @author YunJiao Yang
 */
@Data
public class NamedCacheOptions {
  /** 缓存条目存活时间，默认 30 秒。 */
  private Duration timeToLive = Duration.ofSeconds(30);

  /** 是否允许缓存空值，默认允许。 */
  private boolean cachingNullValues = true;

  /** 缓存键前缀，为空表示不使用额外前缀。 */
  private String keyPrefix;
}
