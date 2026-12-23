package tutorials4j.toolkit.json.component;

import org.springframework.core.Ordered;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 自定义 Jackson 模块，将 {@code Long} 与 {@code long} 序列化为字符串以避免前端 JavaScript 数值溢出，并通过 {@link Ordered}
 * 固定模块执行顺序。
 *
 * @author YunJiao Yang
 */
public class ToolkitSimpleModule extends SimpleModule implements Ordered {
  /** 创建模块并注册 {@code Long} 与 {@code long} 的字符串序列化器。 */
  public ToolkitSimpleModule() {
    super(ToolkitSimpleModule.class.getName());
    // {@code Long} 类型序列化为字符串 —— 避免前端 JavaScript 数值溢出问题 前端js数值溢出问题
    this.addSerializer(Long.class, ToStringSerializer.instance);
    this.addSerializer(Long.TYPE, ToStringSerializer.instance);
  }

  /**
   * 返回模块顺序。
   *
   * @return 模块顺序值 100
   */
  @Override
  public int getOrder() {
    return 100;
  }
}
