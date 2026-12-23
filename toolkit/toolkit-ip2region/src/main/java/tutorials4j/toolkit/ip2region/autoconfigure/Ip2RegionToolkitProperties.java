package tutorials4j.toolkit.ip2region.autoconfigure;

import java.time.Duration;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import tutorials4j.toolkit.core.constant.PropertyConsts;
import tutorials4j.toolkit.ip2region.CachePolicy;

/**
 * ip2region 工具包配置属性，用于指定 IPv4/IPv6 离线数据文件及查询缓存参数。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_IP2REGION)
public class Ip2RegionToolkitProperties {
  /** 应用启动时是否预热并初始化 ip2region 查询实例。 */
  private boolean warmUp = false;

  /** 关闭 ip2region 实例时的等待超时时间。 */
  private Duration closeTimeout = Duration.ofMillis(10000L);

  /** IPv4 离线数据文件位置，支持 classpath 等 Spring 资源路径。 */
  private String v4xdb = "classpath:/ip2region/ip2region_v4.xdb";

  /** IPv6 离线数据文件位置，支持 classpath 等 Spring 资源路径。 */
  private String v6xdb = "classpath:/ip2region/ip2region_v6.xdb";

  /** IPv4 查询参数。 */
  private Ip2RegionOptions v4 = new Ip2RegionOptions();

  /** IPv6 查询参数。 */
  private Ip2RegionOptions v6 = new Ip2RegionOptions();

  /** IPv4 或 IPv6 单个地址族的 ip2region 查询参数。 */
  @Data
  public static class Ip2RegionOptions {
    /** 查询缓存策略。 */
    private CachePolicy cachePolicy = CachePolicy.VIndexCache;

    /** 查询线程数。 */
    private int searchers = 20;

    /** 向量索引缓存切片大小。 */
    private DataSize cacheSliceBytes = DataSize.ofMegabytes(50);

    /** 是否使用公平锁。 */
    private boolean fairLock = false;
  }
}
