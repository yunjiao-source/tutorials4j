package tutorials4j.feature.upms.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.ZoneId;

/**
 * {@link ZoneId} 与数据库字符串之间的 JPA 属性转换器，以时区标识（如 {@code Europe/Paris}）作为存储形式。
 *
 * @author YunJiao Yang
 */
@Converter
public class ZoneIdConverter implements AttributeConverter<ZoneId, String> {
  /**
   * 将 {@link ZoneId} 转换为数据库中的时区标识字符串。
   *
   * @param zoneId 时区，可为 {@code null}
   * @return 时区标识字符串；{@code zoneId} 为 {@code null} 时返回 {@code null}
   */
  @Override
  public String convertToDatabaseColumn(ZoneId zoneId) {
    return zoneId == null ? null : zoneId.getId(); // 例如 "Europe/Paris"
  }

  /**
   * 将数据库中的时区标识字符串转换为 {@link ZoneId}。
   *
   * @param dbData 数据库中的时区标识字符串，可为 {@code null}
   * @return 时区；{@code dbData} 为 {@code null} 时返回 {@code null}
   */
  @Override
  public ZoneId convertToEntityAttribute(String dbData) {
    return dbData == null ? null : ZoneId.of(dbData);
  }
}
