package tutorials4j.toolkit.ip2region.component;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.service.Config;
import org.lionsoul.ip2region.service.Ip2Region;
import org.lionsoul.ip2region.xdb.InetAddressException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.core.io.Resource;
import tutorials4j.toolkit.core.util.ResourceUtils;
import tutorials4j.toolkit.ip2region.autoconfigure.Ip2RegionToolkitProperties;
import tutorials4j.toolkit.ip2region.autoconfigure.Ip2RegionToolkitProperties.Ip2RegionOptions;

/**
 * ip2region 查询组件，按需初始化 IPv4/IPv6 离线数据并对外提供 IP 归属地查询与资源释放能力。
 *
 * @author YunJiao Yang
 */
@Slf4j
@RequiredArgsConstructor
public class Ip2RegionSearcher implements InitializingBean, DisposableBean {
  private final Ip2RegionToolkitProperties properties;
  private final Object initLock = new Object();
  private volatile Ip2Region ip2Region;
  private final AtomicBoolean closed = new AtomicBoolean(false);

  /**
   * 查询指定 IP 的归属地信息。
   *
   * @param ip 待查询的 IP 地址
   * @return 归属地信息；IP 为空或查询失败时返回 {@code null}
   */
  public String search(String ip) {
    if (ip == null || ip.trim().isEmpty()) {
      return null;
    }
    try {
      return getIp2Region().search(ip);
    } catch (InetAddressException | IOException | InterruptedException e) {
      log.error("ip2Region 查询异常", e);
    }

    return null;
  }

  /** 关闭 ip2region 实例，等待在途查询完成；重复调用只会执行一次关闭动作。 */
  @Override
  public void destroy() {
    if (!closed.compareAndSet(false, true)) {
      return;
    }

    final Ip2Region local = this.ip2Region;
    if (local == null) {
      return;
    }

    final Duration closeTimeout = properties.getCloseTimeout();
    final long timeoutMs = closeTimeout == null ? 0L : closeTimeout.toMillis();

    try {
      local.close(timeoutMs);
      if (log.isDebugEnabled()) {
        log.debug("ip2Region 已关闭");
      }
    } catch (Exception e) {
      log.warn("关闭 ip2Region 异常", e);
    } finally {
      this.ip2Region = null;
    }
  }

  private Ip2Region getIp2Region() {
    Ip2Region local = this.ip2Region;
    if (local != null) {
      return local;
    }

    if (closed.get()) {
      throw new IllegalStateException("Ip2Region 已关闭，无法再初始化");
    }

    synchronized (initLock) {
      // double check
      local = this.ip2Region;
      if (local != null) {
        return local;
      }
      if (closed.get()) {
        throw new IllegalStateException("Ip2Region 已关闭，无法再初始化");
      }

      local = doInit();
      this.ip2Region = local;
      return local;
    }
  }

  private Ip2Region doInit() {
    Resource v4Res = ResourceUtils.getInstance().getResource(properties.getV4xdb());
    Resource v6Res = ResourceUtils.getInstance().getResource(properties.getV6xdb());
    long start = System.currentTimeMillis();
    try {
      final Ip2RegionOptions v4Options = properties.getV4();
      final Config v4Config =
          Config.custom()
              .setCachePolicy(v4Options.getCachePolicy().ordinal())
              .setSearchers(v4Options.getSearchers())
              .setCacheSliceBytes(Math.toIntExact(v4Options.getCacheSliceBytes().toBytes()))
              .setXdbFile(v4Res.getFile())
              .setFairLock(v4Options.isFairLock())
              .asV4();

      final Ip2RegionOptions v6Options = properties.getV6();
      final Config v6Config =
          Config.custom()
              .setCachePolicy(v6Options.getCachePolicy().ordinal())
              .setSearchers(v6Options.getSearchers())
              .setCacheSliceBytes(Math.toIntExact(v6Options.getCacheSliceBytes().toBytes()))
              .setXdbFile(v6Res.getFile())
              .setFairLock(v6Options.isFairLock())
              .asV6();

      final Ip2Region instance = Ip2Region.create(v4Config, v6Config);

      if (log.isDebugEnabled()) {
        log.debug(
            "ip2Region 加载完成, v4xdb={}, v6xdb={}, cost={}ms",
            properties.getV4xdb(),
            properties.getV6xdb(),
            System.currentTimeMillis() - start);
      }
      return instance;
    } catch (Exception e) {
      // 初始化失败，抛出运行时异常，并允许后续调用重试
      throw new IllegalStateException(
          "ip2Region 初始化失败: v4xdb=" + properties.getV4xdb() + ", v6xdb=" + properties.getV6xdb(),
          e);
    }
  }

  /** 预先初始化 ip2region 实例，避免首次查询时承担加载开销。 */
  public void warmUp() {
    getIp2Region();
  }

  /**
   * 判断 ip2region 实例是否已初始化。
   *
   * @return 已初始化返回 {@code true}，否则返回 {@code false}
   */
  public boolean isInitialized() {
    return ip2Region != null;
  }

  /**
   * 根据配置决定是否在属性注入后预热 ip2region 实例。
   *
   * @throws Exception 预热初始化失败时抛出异常
   */
  @Override
  public void afterPropertiesSet() throws Exception {
    if (properties.isWarmUp()) {
      warmUp();
    }
  }
}
