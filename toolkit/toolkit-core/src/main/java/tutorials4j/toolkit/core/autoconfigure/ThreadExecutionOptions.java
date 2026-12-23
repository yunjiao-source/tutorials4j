package tutorials4j.toolkit.core.autoconfigure;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import java.time.Duration;
import lombok.Getter;
import lombok.Setter;

/**
 * 普通线程池执行参数。
 *
 * <p>在 {@link ScheduledExecutionOptions} 基础上扩展最大线程数、队列容量、空闲线程回收等参数， 并通过 {@link
 * #withDefaults(ThreadExecutionOptions)} 与默认值合并。
 *
 * @author YunJiao Yang
 */
@Getter
@Setter
public class ThreadExecutionOptions extends ScheduledExecutionOptions {
  /** 最大线程数 */
  private Integer maximumPoolSize;

  /** 任务队列容量 */
  private Integer queueCapacity;

  /** 是否允许核心线程空闲超时后回收 */
  private Boolean allowCoreThreadTimeOut;

  /** 非核心线程空闲存活时间 */
  private Duration keepAlive;

  /**
   * 使用默认值补全入参中未设置的字段。
   *
   * @param options 自定义执行参数，字段为 null 时使用默认值
   * @return 合并后的新参数对象，不修改入参
   */
  public static ThreadExecutionOptions withDefaults(ThreadExecutionOptions options) {
    int core = Runtime.getRuntime().availableProcessors() + 1;
    ThreadExecutionOptions defaultOptions = new ThreadExecutionOptions();
    defaultOptions.setDaemon(false);
    defaultOptions.setCorePoolSize(core);
    defaultOptions.setThreadNamePrefix("thread-pool-");
    defaultOptions.setAwaitTermination(true);
    defaultOptions.setAwaitTerminationPeriod(Duration.ofSeconds(30));
    defaultOptions.setMaximumPoolSize(core * 2);
    defaultOptions.setQueueCapacity(1000);
    defaultOptions.setAllowCoreThreadTimeOut(true);
    defaultOptions.setKeepAlive(Duration.ofHours(1));
    BeanUtil.copyProperties(options, defaultOptions, CopyOptions.create().setIgnoreNullValue(true));
    return defaultOptions;
  }
}
