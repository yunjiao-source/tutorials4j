package tutorials4j.toolkit.core.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * Toolkit 配置属性。
 *
 * <p>聚合线程池相关配置，以 {@link PropertyConsts#PROPERTY_TOOLKIT} 为前缀绑定配置文件， 分别对应计划任务线程池与普通线程池的执行参数。
 *
 * @author YunJiao Yang
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT)
public class ToolkitProperties {
  /** 计划任务线程池配置 */
  @NestedConfigurationProperty
  private ScheduledExecutionOptions scheduledThreadPoolExecutor = new ScheduledExecutionOptions();

  /** 普通线程池配置 */
  @NestedConfigurationProperty
  private ThreadExecutionOptions threadPoolExecutor = new ThreadExecutionOptions();
}
