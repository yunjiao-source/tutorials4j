package tutorials4j.toolkit.data.convert;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Collections;
import java.util.List;
import org.apache.commons.lang3.ObjectUtils;
import tutorials4j.toolkit.json.util.GsonUtils;

/**
 * {@code List<String>} 与 JSON 字符串之间的 JPA 属性转换器。
 *
 * <p>用于将实体的字符串列表字段以 JSON 字符串形式持久化到数据库，读取时再反序列化还原；空值场景下分别返回 {@code null} 与空列表。
 *
 * @author YunJiao Yang
 */
@Converter
public class ListAttributeConverter implements AttributeConverter<List<String>, String> {

  /**
   * 将字符串列表转换为 JSON 字符串存入数据库。
   *
   * @param object 待转换的列表数据
   * @return JSON 字符串；列表为空时返回 {@code null}
   */
  @Override
  public String convertToDatabaseColumn(List<String> object) {
    if (ObjectUtils.isEmpty(object)) {
      return null;
    }
    return GsonUtils.getInstance().toJson(object);
  }

  /**
   * 将数据库中的 JSON 字符串还原为字符串列表。
   *
   * @param json 数据库存储的 JSON 字符串
   * @return 还原后的列表；JSON 为空时返回空列表
   */
  @Override
  public List<String> convertToEntityAttribute(String json) {
    if (ObjectUtils.isEmpty(json)) {
      return Collections.emptyList();
    }
    return GsonUtils.getInstance().toList(json, String.class);
  }
}
