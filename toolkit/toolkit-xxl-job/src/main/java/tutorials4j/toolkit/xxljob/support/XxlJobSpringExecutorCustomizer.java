package tutorials4j.toolkit.xxljob.support;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;

/**
 * XXL-JOB 执行器定制器，用于在自动装配创建执行器后补充个性化配置。
 *
 * @author Yun Jiao
 */
@FunctionalInterface
public interface XxlJobSpringExecutorCustomizer {
  /**
   * 定制执行器配置。
   *
   * @param executor 待定制的执行器
   */
  void customize(XxlJobSpringExecutor executor);
}
