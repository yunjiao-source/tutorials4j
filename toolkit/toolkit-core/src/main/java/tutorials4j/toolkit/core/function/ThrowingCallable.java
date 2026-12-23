package tutorials4j.toolkit.core.function;

/**
 * 可抛出受检异常的函数式调用接口。
 *
 * @param <V> 调用返回值类型
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface ThrowingCallable<V> {
  /**
   * 执行调用并返回结果。
   *
   * @return 调用结果
   * @throws Throwable 调用过程中抛出的异常
   */
  V call() throws Throwable;
}
