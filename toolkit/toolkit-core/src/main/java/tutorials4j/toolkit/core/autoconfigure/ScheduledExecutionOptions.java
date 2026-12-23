package tutorials4j.toolkit.core.autoconfigure;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import java.time.Duration;
import lombok.Data;

/**
 * 计划任务线程池执行参数。
 *
 * <p>描述守护线程标记、核心线程数、线程名称前缀以及关闭时的等待策略， 并通过 {@link #withDefaults(ScheduledExecutionOptions)} 与默认值合并。
 *
 * @author YunJiao Yang
 */
@Data
public class ScheduledExecutionOptions {
  /** 是否创建守护线程 */
  private Boolean daemon;

  /** 核心线程数 */
  private Integer corePoolSize;

  /** 线程名称前缀 */
  private String threadNamePrefix;

  /** 关闭时是否等待线程池终结 */
  private Boolean awaitTermination;

  /** 等待线程池终结的超时时间 */
  private Duration awaitTerminationPeriod;

  /**
   * 使用默认值补全入参中未设置的字段。
   *
   * @param options 自定义执行参数，字段为 null 时使用默认值
   * @return 合并后的新参数对象，不修改入参
   */
  public static ScheduledExecutionOptions withDefaults(ScheduledExecutionOptions options) {
    int core = Runtime.getRuntime().availableProcessors() + 1;
    ScheduledExecutionOptions defaultOptions = new ScheduledExecutionOptions();
    defaultOptions.setDaemon(false);
    defaultOptions.setCorePoolSize(core);
    defaultOptions.setThreadNamePrefix("schedule-pool-");
    defaultOptions.setAwaitTermination(true);
    defaultOptions.setAwaitTerminationPeriod(Duration.ofSeconds(30));
    BeanUtil.copyProperties(options, defaultOptions, CopyOptions.create().setIgnoreNullValue(true));
    return defaultOptions;
  }
}
