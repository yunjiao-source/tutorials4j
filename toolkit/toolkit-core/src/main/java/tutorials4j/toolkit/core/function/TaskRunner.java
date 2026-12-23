package tutorials4j.toolkit.core.function;

import java.util.Map;

/**
 * 任务执行函数式接口。
 *
 * <p>以业务参数为输入执行一项任务，便于通过 Lambda 表达式定义任务逻辑。
 *
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface TaskRunner {
  /**
   * 执行任务。
   *
   * @param params 任务参数
   */
  void run(Map<String, String> params);
}
