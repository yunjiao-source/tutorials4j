package tutorials4j.toolkit.data.mybatisplus.interceptor;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import org.springframework.core.Ordered;

/**
 * MyBatis-Plus 拦截器自定义器，用于向 {@link MybatisPlusInterceptor} 追加内部拦截器。
 *
 * <p>实现 {@link Ordered} 以便按顺序应用多个自定义器，并提供接口以声明其负责的内部拦截器类型。
 *
 * @author YunJiao Yang
 */
@FunctionalInterface
public interface MybatisPlusInterceptorCustomizer extends Ordered {
  /**
   * 向拦截器追加内部拦截器。
   *
   * @param interceptor MyBatis-Plus 拦截器实例
   */
  void custom(MybatisPlusInterceptor interceptor);

  /**
   * 返回自定义器的执行顺序，默认最低优先级。
   *
   * @return 顺序值
   */
  @Override
  default int getOrder() {
    return Ordered.LOWEST_PRECEDENCE;
  }

  /**
   * 返回该自定义器负责的内部拦截器类型。
   *
   * @return 内部拦截器类型；默认不声明时返回 {@code null}
   */
  default Class<? extends InnerInterceptor> getInterceptorClass() {
    return null;
  }
}
