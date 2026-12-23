package tutorials4j.toolkit.p6spy;

import com.p6spy.engine.spy.appender.MessageFormattingStrategy;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * p6spy 日志格式化策略，以统一格式输出时间、连接、耗时、类别与 SQL。
 *
 * @author YunJiao Yang
 */
public class LoggingMessageFormattingStrategy implements MessageFormattingStrategy {
  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");

  /**
   * 格式化 p6spy 捕获的 SQL 执行信息。
   *
   * @param connectionId 数据库连接 ID
   * @param now 日志框架传入的时间文本（未使用）
   * @param elapsed SQL 执行耗时（毫秒）
   * @param category 语句类别
   * @param prepared 预编译 SQL（未使用）
   * @param sql 实际执行的 SQL
   * @param url 数据库连接地址（未使用）
   * @return 格式化后的日志文本
   */
  @Override
  public String formatMessage(
      int connectionId,
      String now,
      long elapsed,
      String category,
      String prepared,
      String sql,
      String url) {
    return String.format(
        "[%s] | 连接ID: %d | 耗时: %sms | %s | SQL: %s",
        ZonedDateTime.now().format(FORMATTER), connectionId, elapsed, category, sql);
  }
}
