package tutorials4j.toolkit.core.metrics;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 指标配置选项。
 *
 * <p>控制指标统计开关、全局标签以及需要统计的百分位。
 *
 * @author Yun Jiao
 */
@Data
public class MetricsOptions {
  /** 是否启用指标统计，默认 true */
  private boolean enabled = true;

  /** 额外全局标签，如 application=myapp，会附加到所有指标上 */
  private List<String> tags = new ArrayList<>();

  /** 百分位值，默认 50、95、99 分位，对应 p50、p95、p99 */
  private double[] percentiles = {0.5, 0.95, 0.99};
}
