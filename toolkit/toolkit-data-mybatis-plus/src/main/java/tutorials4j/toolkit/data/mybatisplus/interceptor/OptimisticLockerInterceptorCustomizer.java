package tutorials4j.toolkit.data.mybatisplus.interceptor;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;

/**
 * 乐观锁拦截器自定义器。
 *
 * <p>向 MyBatis Plus 拦截器中添加 {@link OptimisticLockerInnerInterceptor}， 用于实现基于版本号的乐观锁机制。
 *
 * @author YunJiao Yang
 * @see OptimisticLockerInnerInterceptor
 */
public class OptimisticLockerInterceptorCustomizer implements MybatisPlusInterceptorCustomizer {

  /**
   * 向拦截器中添加乐观锁拦截器。
   *
   * @param interceptor MyBatis Plus 拦截器实例
   */
  @Override
  public void custom(MybatisPlusInterceptor interceptor) {
    interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
  }

  /**
   * 返回乐观锁拦截器的执行顺序。
   *
   * @return 拦截器顺序值
   */
  @Override
  public int getOrder() {
    return 200;
  }

  /**
   * 返回该自定义器负责的内部拦截器类型。
   *
   * @return {@link OptimisticLockerInnerInterceptor} 类型
   */
  @Override
  public Class<? extends InnerInterceptor> getInterceptorClass() {
    return OptimisticLockerInnerInterceptor.class;
  }
}
