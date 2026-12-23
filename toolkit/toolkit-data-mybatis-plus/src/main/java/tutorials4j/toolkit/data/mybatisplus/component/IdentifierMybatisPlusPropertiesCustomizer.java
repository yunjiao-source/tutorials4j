package tutorials4j.toolkit.data.mybatisplus.component;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusPropertiesCustomizer;
import tutorials4j.toolkit.data.mybatisplus.support.SnowflakeIdentifierGenerator;

/**
 * 将 MyBatis-Plus 全局主键生成器替换为雪花算法实现的自定义器。
 *
 * @author YunJiao Yang
 */
public class IdentifierMybatisPlusPropertiesCustomizer implements MybatisPlusPropertiesCustomizer {

  /**
   * 将全局主键生成器设置为 {@link SnowflakeIdentifierGenerator}。
   *
   * @param properties MyBatis-Plus 配置属性
   */
  @Override
  public void customize(MybatisPlusProperties properties) {
    properties.getGlobalConfig().setIdentifierGenerator(new SnowflakeIdentifierGenerator());
  }
}
