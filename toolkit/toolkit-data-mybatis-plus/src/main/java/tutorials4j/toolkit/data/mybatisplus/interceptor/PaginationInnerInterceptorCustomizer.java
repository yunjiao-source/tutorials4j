package tutorials4j.toolkit.data.mybatisplus.interceptor;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import lombok.RequiredArgsConstructor;

/**
 * 分页拦截器自定义器。
 *
 * <p>向 MyBatis Plus 拦截器中添加 {@link PaginationInnerInterceptor}， 用于实现数据库物理分页功能，并指定数据库类型。
 *
 * @author YunJiao Yang
 * @see PaginationInnerInterceptor
 */
@RequiredArgsConstructor
public class PaginationInnerInterceptorCustomizer implements MybatisPlusInterceptorCustomizer {
  private final DbType dbType;

  /**
   * 向拦截器中添加指定数据库类型的分页拦截器。
   *
   * @param interceptor MyBatis Plus 拦截器实例
   */
  @Override
  public void custom(MybatisPlusInterceptor interceptor) {
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(dbType));
  }

  /**
   * 返回分页拦截器的执行顺序。
   *
   * @return 拦截器顺序值
   */
  @Override
  public int getOrder() {
    return 100;
  }

  /**
   * 返回该自定义器负责的内部拦截器类型。
   *
   * @return {@link PaginationInnerInterceptor} 类型
   */
  @Override
  public Class<? extends InnerInterceptor> getInterceptorClass() {
    return PaginationInnerInterceptor.class;
  }
}
