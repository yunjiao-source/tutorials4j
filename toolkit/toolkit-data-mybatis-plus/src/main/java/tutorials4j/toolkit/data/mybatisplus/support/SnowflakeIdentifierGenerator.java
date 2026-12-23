package tutorials4j.toolkit.data.mybatisplus.support;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import tutorials4j.toolkit.core.util.SnowflakeUtils;

/**
 * 基于雪花算法的 MyBatis-Plus 主键生成器。
 *
 * <p>同时支持数值型与字符串型主键生成，两种方式共用同一雪花算法序列。
 *
 * @author YunJiao Yang
 */
public class SnowflakeIdentifierGenerator implements IdentifierGenerator {

  /**
   * 生成字符串形式的主键。
   *
   * @param entity 待插入的实体对象（当前未使用）
   * @return 字符串形式的雪花 ID
   */
  @Override
  public String nextUUID(Object entity) {
    return SnowflakeUtils.nextIdStr();
  }

  /**
   * 生成数值型主键。
   *
   * @param entity 待插入的实体对象（当前未使用）
   * @return {@code Long} 类型雪花 ID
   */
  @Override
  public Number nextId(Object entity) {
    return SnowflakeUtils.nextId();
  }
}
