package tutorials4j.toolkit.satoken.component;

import cn.dev33.satoken.log.SaLog;
import lombok.extern.slf4j.Slf4j;

/**
 * 将 Sa-Token 的日志调用桥接到 SLF4J 日志实现。
 *
 * @author YunJiao Yang
 */
@Slf4j
public class SaLogForSlf4j implements SaLog {

  /**
   * 输出 TRACE 级别日志。
   *
   * @param str 日志模板
   * @param args 日志模板参数
   */
  @Override
  public void trace(String str, Object... args) {
    log.trace(str, args);
  }

  /**
   * 输出 DEBUG 级别日志。
   *
   * @param str 日志模板
   * @param args 日志模板参数
   */
  @Override
  public void debug(String str, Object... args) {
    log.debug(str, args);
  }

  /**
   * 输出 INFO 级别日志。
   *
   * @param str 日志模板
   * @param args 日志模板参数
   */
  @Override
  public void info(String str, Object... args) {
    log.info(str, args);
  }

  /**
   * 输出 WARN 级别日志。
   *
   * @param str 日志模板
   * @param args 日志模板参数
   */
  @Override
  public void warn(String str, Object... args) {
    log.warn(str, args);
  }

  /**
   * 输出 ERROR 级别日志。
   *
   * @param str 日志模板
   * @param args 日志模板参数
   */
  @Override
  public void error(String str, Object... args) {
    log.error(str, args);
  }

  /**
   * 输出 FATAL 级别日志，SLF4J 没有 FATAL 级别，因此按 ERROR 级别输出。
   *
   * @param str 日志模板
   * @param args 日志模板参数
   */
  @Override
  public void fatal(String str, Object... args) {
    log.error(str, args);
  }
}
