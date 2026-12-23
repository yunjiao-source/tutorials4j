package tutorials4j.toolkit.cache.caffeine.autoconfigure;

import java.time.Duration;
import lombok.Data;

/**
 * 单个命名缓存的 Caffeine 配置项。
 *
 * @author YunJiao Yang
 */
@Data
public class NamedCacheOptions {
  /** 写入后过期时间，默认 30 秒。 */
  private Duration expireAfterWrite = Duration.ofSeconds(30);

  /** 访问后过期时间，为空表示不启用。 */
  private Duration expireAfterAccess;

  /** 是否记录缓存统计信息。 */
  private boolean recordStats = false;

  /** 初始容量，为空表示使用 Caffeine 默认值。 */
  private Integer initialCapacity;

  /** 缓存最大条目数，默认 2000。 */
  private int maximumSize = 2000;
}
