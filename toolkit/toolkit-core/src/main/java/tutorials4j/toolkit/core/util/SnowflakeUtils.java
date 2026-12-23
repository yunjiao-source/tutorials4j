package tutorials4j.toolkit.core.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 雪花算法 ID 生成工具类。
 *
 * <p>基于 Hutool {@link Snowflake} 生成全局唯一的长整型 ID，支持通过系统属性配置工作节点与数据中心编号， 未配置或配置非法时使用默认值 1。
 *
 * @author YunJiao Yang
 */
@Slf4j
public class SnowflakeUtils {
  /** 工作节点编号所属系统属性名 */
  public static final String PRO_WORKER_ID = "TUTORIALS4J_WORKER_ID";

  /** 数据中心编号所属系统属性名 */
  public static final String PRO_DATACENTER_ID = "TUTORIALS4J_DATACENTER_ID";

  private static Snowflake snowflake;

  /** 私有构造，工具类不允许实例化。 */
  private SnowflakeUtils() {}

  private static synchronized void initSnowflake() {
    if (snowflake != null) {
      return;
    }

    long datacenterId = 1;
    String datacenterIdStr = System.getProperty(PRO_DATACENTER_ID);
    if (StringUtils.isNotBlank(datacenterIdStr)) {
      try {
        datacenterId = Long.parseLong(datacenterIdStr);
      } catch (NumberFormatException e) {
        log.warn("环境变量 {} 应该设置数字值，实际值 {}；系统将默认 1", PRO_DATACENTER_ID, datacenterIdStr);
      }
    }

    long workerId = 1;
    String workerIdStr = System.getProperty(PRO_WORKER_ID);
    if (StringUtils.isNotBlank(workerIdStr)) {
      try {
        workerId = Long.parseLong(workerIdStr);
      } catch (NumberFormatException e) {
        log.warn("环境变量 {} 应该设置数字值，实际值 {}；系统将默认 1", PRO_WORKER_ID, workerIdStr);
      }
    }

    snowflake = IdUtil.getSnowflake(workerId, datacenterId);

    log.info("雪花算法工具初始化完成，worker={}, datacenter={}", workerId, datacenterId);
  }

  /**
   * 生成下一个雪花算法 ID。
   *
   * @return 全局唯一的长整型 ID
   */
  public static long nextId() {
    if (snowflake == null) {
      initSnowflake();
    }
    return snowflake.nextId();
  }

  /**
   * 生成下一个雪花算法 ID 的字符串形式。
   *
   * @return 全局唯一的数字字符串 ID
   */
  public static String nextIdStr() {
    if (snowflake == null) {
      initSnowflake();
    }
    return snowflake.nextIdStr();
  }
}
