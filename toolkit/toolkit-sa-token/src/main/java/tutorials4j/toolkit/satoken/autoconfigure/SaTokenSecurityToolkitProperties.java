package tutorials4j.toolkit.satoken.autoconfigure;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import tutorials4j.toolkit.core.constant.PropertyConsts;

/**
 * Sa-Token 安全工具包配置属性，包含过滤器、拦截器与权限缓存三部分配置。
 *
 * @author YunJiao Yang
 */
@Data
@ConfigurationProperties(prefix = PropertyConsts.PROPERTY_TOOLKIT_SECURITY_SA_TOKEN)
public class SaTokenSecurityToolkitProperties {
  /** 过滤器配置 */
  private FilterOptions filter = new FilterOptions();

  /** 拦截器配置 */
  private InterceptorOptions interceptor = new InterceptorOptions();

  /** 权限缓存配置 */
  private PermissionOptions permission = new PermissionOptions();

  /** 权限与角色查询结果的缓存配置。 */
  @Data
  public static class PermissionOptions {
    /** 角色权限缓存的键前缀 */
    private String roleKeyPrefix = "satoken:role-find-permission:";

    /** 角色权限缓存的过期时间 */
    private Duration roleKeyExpired = Duration.ofMinutes(30);

    /** 用户角色缓存的键前缀 */
    private String userKeyPrefix = "satoken:user-find-role:";

    /** 用户角色缓存的过期时间 */
    private Duration userKeyDuration = Duration.ofMinutes(30);
  }

  /** Sa-Token 过滤器配置。 */
  @Data
  public static class FilterOptions {
    /** 过滤器拦截的 URL 列表 */
    private List<String> includeUrls = List.of("/**");

    /** 过滤器放行的 URL 列表 */
    private List<String> excludeUrls = new ArrayList<>();

    /** 白名单 URL 列表，命中后跳过后续鉴权 */
    private List<String> whiteUrls = new ArrayList<>();

    /** 禁止访问的 URL 列表 */
    private List<String> blockUrls = new ArrayList<>();

    /** 参与鉴权的策略名称列表 */
    private List<String> authStrategies = new ArrayList<>();

    /** 在鉴权之前执行的策略名称列表 */
    private List<String> beforeAuthStrategies = new ArrayList<>();
  }

  /** Sa-Token 拦截器配置。 */
  @Data
  public static class InterceptorOptions {
    /** 拦截器执行的参数函数名称列表 */
    private List<String> paramFunctions = new ArrayList<>();

    /** 是否同时处理 Sa-Token 注解 */
    private boolean handleAnnotation = true;

    /** 拦截器包含的路径模式 */
    private List<String> includePathPatterns = List.of("/**");

    /** 拦截器排除的路径模式 */
    private List<String> excludePathPatterns = new ArrayList<>();
  }
}
