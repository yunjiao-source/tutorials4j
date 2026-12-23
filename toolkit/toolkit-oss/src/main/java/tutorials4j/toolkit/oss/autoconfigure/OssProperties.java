package tutorials4j.toolkit.oss.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import tutorials4j.toolkit.core.constant.PropertyConsts;
import tutorials4j.toolkit.core.metrics.MetricsOptions;

/**
 * OSS 工具包配置属性，绑定 {@code tutorials4j.toolkit.oss} 前缀下的配置项。
 *
 * @author Yun Jiao
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_OSS)
public class OssProperties {
  /** 随机目录生成配置 */
  @NestedConfigurationProperty
  private final RandomFolderOptions randomFolder = new RandomFolderOptions();

  /** 指标相关配置（如监控埋点） */
  @NestedConfigurationProperty private final MetricsOptions metrics = new MetricsOptions();
}
