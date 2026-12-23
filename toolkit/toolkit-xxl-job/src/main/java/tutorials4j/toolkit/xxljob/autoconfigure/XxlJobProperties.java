package tutorials4j.toolkit.xxljob.autoconfigure;

import java.time.Duration;
import java.time.Period;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * XXL-JOB 工具包配置属性，包含调度中心与执行器两组配置。
 *
 * @author Yun Jiao
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_XXL_JOB)
public class XxlJobProperties {
  /** 调度中心配置。 */
  private AdminOptions admin = new AdminOptions();

  /** 执行器配置。 */
  private ExecutorOptions executor = new ExecutorOptions();

  /** XXL-JOB 调度中心配置。 */
  @Data
  public static class AdminOptions {
    /** 调度中心地址，多个地址用逗号分隔。 */
    private String addresses = "http://127.0.0.1:8081";

    /** 调度中心通讯超时时间，默认 5 秒。 */
    private Duration timeout = Duration.ofSeconds(5);
  }

  /** XXL-JOB 执行器配置。 */
  @Data
  public static class ExecutorOptions {
    /** 执行器启用开关，关闭时不初始化执行器。 */
    private boolean enabled = true;

    /** 执行器 AppName，作为心跳注册分组依据；为空时关闭自动注册。 */
    private String appName = "xxl-job-executor-sample";

    /** 调度中心通讯 TOKEN，用于安全性校验。 */
    private String accessToken = "default_token";

    /** 执行器 IP，为空时自动获取；多网卡场景可手动指定通讯使用的 IP。 */
    private String ip;

    /** 执行器端口，小于等于 0 时自动获取。 */
    private int port = 9999;

    /** 执行器注册地址，为空时使用内嵌服务的 IP:PORT；适用于容器动态 IP 与端口映射场景。 */
    private String address;

    /** 执行器运行日志文件的磁盘存储路径，为空时使用默认路径。 */
    private String logPath = "xxl-job-logs";

    /** 执行器日志保存天数，大于等于 3 时启用自动清理，否则关闭。 */
    private Period logRetentionDays = Period.ofDays(30);

    /** Bean 模式任务扫描时忽略的包路径前缀，多个包路径用逗号分隔。 */
    private String excludedPackage = "org.springframework";

    /** 是否启用 GLUE 模式任务；关闭时仅支持 Bean 模式任务。 */
    private boolean glueEnabled = true;
  }
}
