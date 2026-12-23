package tutorials4j.toolkit.core.context;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

/**
 * 基于方法的表达式求值器。
 *
 * <p>以目标方法及其参数为上下文计算表达式结果，常用于解析方法参数上的注解表达式。
 *
 * @author YunJiao Yang
 */
public interface MethodBasedExpressionEvaluator {
  /**
   * 计算方法参数上下文中的表达式值。
   *
   * @param method 表达式关联的方法
   * @param arguments 方法参数值
   * @param expression 待计算的表达式
   * @param resultType 结果类型
   * @param variables 附加变量，可在表达式中通过变量名引用
   * @param <T> 结果类型
   * @return 表达式计算结果
   */
  <T> T getValue(
      Method method,
      Object[] arguments,
      String expression,
      Class<T> resultType,
      Map<String, Object> variables);

  /**
   * 计算方法参数上下文中的表达式值，不附加额外变量。
   *
   * @param method 表达式关联的方法
   * @param arguments 方法参数值
   * @param expression 待计算的表达式
   * @param resultType 结果类型
   * @param <T> 结果类型
   * @return 表达式计算结果
   */
  default <T> T getValue(
      Method method, Object[] arguments, String expression, Class<T> resultType) {
    return getValue(method, arguments, expression, resultType, Collections.emptyMap());
  }
}
