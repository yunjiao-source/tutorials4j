package tutorials4j.toolkit.json.util;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Setter;
import tools.jackson.core.JsonParser;
import tools.jackson.core.TreeNode;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.type.TypeFactory;

/**
 * Jackson 工具类，基于静态单例封装常用的 JSON 序列化、反序列化与类型转换操作。
 *
 * @author YunJiao Yang
 */
@Setter
public class JacksonUtils {
  private ObjectMapper objectMapper;

  /** 全局共享的 Jackson 工具类单例 */
  public static final JacksonUtils instance = new JacksonUtils();

  /**
   * 将对象序列化为 JSON 字符串。
   *
   * @param domain 待序列化对象
   * @return JSON 字符串
   */
  public <T> String toJson(T domain) {
    return objectMapper.writeValueAsString(domain);
  }

  /**
   * 将对象转换为 JsonNode。
   *
   * @param domain 待转换对象
   * @return JsonNode
   */
  public <T> JsonNode toNode(T domain) {
    return objectMapper.valueToTree(domain);
  }

  /**
   * 将源对象转换为指定类型。
   *
   * @param fromValue 源对象
   * @param toValueType 目标类型
   * @return 转换后的对象
   */
  public <T> T convertValue(Object fromValue, Class<T> toValueType) {
    return objectMapper.convertValue(fromValue, toValueType);
  }

  /**
   * 将树节点转换为指定类型的对象。
   *
   * @param n 树节点
   * @param valueType 目标类型
   * @return 转换后的对象
   */
  public <T> T treeToValue(TreeNode n, Class<T> valueType) {
    return objectMapper.convertValue(n, valueType);
  }

  /**
   * 获取底层 ObjectMapper 使用的类型工厂。
   *
   * @return 类型工厂
   */
  public TypeFactory getTypeFactory() {
    return objectMapper.getTypeFactory();
  }

  /**
   * 将 JSON 字符串反序列化为指定类型的对象。
   *
   * @param content JSON 字符串
   * @param valueType 目标类型
   * @return 反序列化后的对象
   */
  public <T> T toObject(String content, Class<T> valueType) {
    return objectMapper.readValue(content, valueType);
  }

  /**
   * 将键值对数据转换为指定类型的对象。
   *
   * @param content 键值对数据
   * @param valueType 目标类型
   * @return 转换后的对象
   */
  public <T> T toObject(Map<String, Object> content, Class<T> valueType) {
    return objectMapper.convertValue(content, valueType);
  }

  /**
   * 将 JSON 字符串按泛型类型引用反序列化。
   *
   * @param content JSON 字符串
   * @param typeReference 泛型类型引用
   * @return 反序列化后的对象
   */
  public <T> T toObject(String content, TypeReference<T> typeReference) {
    return objectMapper.readValue(content, typeReference);
  }

  /**
   * 将输入流按泛型类型引用反序列化。
   *
   * @param inputStream JSON 输入流
   * @param typeReference 泛型类型引用
   * @return 反序列化后的对象
   */
  public <T> T toObject(InputStream inputStream, TypeReference<T> typeReference) {
    return objectMapper.readValue(inputStream, typeReference);
  }

  /**
   * 将 JSON 字符串按 JavaType 反序列化。
   *
   * @param content JSON 字符串
   * @param javaType 目标 JavaType
   * @return 反序列化后的对象
   */
  public <T> T toObject(String content, JavaType javaType) {
    return objectMapper.readValue(content, javaType);
  }

  /**
   * 将输入流按 JavaType 反序列化。
   *
   * @param inputStream JSON 输入流
   * @param javaType 目标 JavaType
   * @return 反序列化后的对象
   */
  public <T> T toObject(InputStream inputStream, JavaType javaType) {
    return objectMapper.readValue(inputStream, javaType);
  }

  /**
   * 将 JSON 数组字符串反序列化为指定元素类型的列表。
   *
   * @param content JSON 数组字符串
   * @param clazz 元素类型
   * @return 反序列化后的列表
   */
  public <T> List<T> toList(String content, Class<T> clazz) {
    JavaType javaType = objectMapper.getTypeFactory().constructParametricType(List.class, clazz);
    return toObject(content, javaType);
  }

  /**
   * 将 JSON 对象字符串反序列化为指定键值类型的 Map。
   *
   * @param content JSON 对象字符串
   * @param keyClass 键类型
   * @param valueClass 值类型
   * @return 反序列化后的 Map
   */
  public <K, V> Map<K, V> toMap(String content, Class<K> keyClass, Class<V> valueClass) {
    JavaType javaType =
        objectMapper.getTypeFactory().constructMapType(Map.class, keyClass, valueClass);
    return toObject(content, javaType);
  }

  /**
   * 将 JSON 对象字符串反序列化为 Map。
   *
   * @param content JSON 对象字符串
   * @return 键为 String、值为 Object 的 Map
   */
  public Map<String, Object> toMap(String content) {
    return toMap(content, String.class, Object.class);
  }

  /**
   * 将 JSON 输入流反序列化为指定键值类型的 Map。
   *
   * @param inputStream JSON 输入流
   * @param keyClass 键类型
   * @param valueClass 值类型
   * @return 反序列化后的 Map
   */
  public <K, V> Map<K, V> toMap(InputStream inputStream, Class<K> keyClass, Class<V> valueClass) {
    JavaType javaType =
        objectMapper.getTypeFactory().constructMapType(Map.class, keyClass, valueClass);
    return toObject(inputStream, javaType);
  }

  /**
   * 将 JSON 输入流反序列化为 Map。
   *
   * @param inputStream JSON 输入流
   * @return 键为 String、值为 Object 的 Map
   */
  public Map<String, Object> toMap(InputStream inputStream) {
    return toMap(inputStream, String.class, Object.class);
  }

  /**
   * 将 JSON 数组字符串反序列化为指定元素类型的集合。
   *
   * @param content JSON 数组字符串
   * @param clazz 元素类型
   * @return 反序列化后的集合
   */
  public <T> Set<T> toSet(String content, Class<T> clazz) {
    JavaType javaType = getTypeFactory().constructCollectionLikeType(Set.class, clazz);
    return toObject(content, javaType);
  }

  /**
   * 将 JSON 数组字符串反序列化为指定元素类型的数组。
   *
   * @param content JSON 数组字符串
   * @param clazz 元素类型
   * @return 反序列化后的数组
   */
  public <T> T[] toArray(String content, Class<T> clazz) {
    JavaType javaType = getTypeFactory().constructArrayType(clazz);
    return toObject(content, javaType);
  }

  /**
   * 将 JSON 数组字符串反序列化为数组。
   *
   * @param content JSON 数组字符串
   * @return 反序列化后的数组
   */
  public <T> T[] toArray(String content) {
    return toObject(content, new TypeReference<T[]>() {});
  }

  /**
   * 将 JSON 字符串解析为 JsonNode。
   *
   * @param content JSON 字符串
   * @return JsonNode
   */
  public JsonNode toNode(String content) {
    return objectMapper.readTree(content);
  }

  /**
   * 从 JSON 解析器读取 JsonNode。
   *
   * @param jsonParser JSON 解析器
   * @return JsonNode
   */
  public JsonNode toNode(JsonParser jsonParser) {
    return objectMapper.readTree(jsonParser);
  }

  /**
   * 创建 JSON 解析器。
   *
   * @param content JSON 字符串
   * @return JSON 解析器
   */
  public JsonParser createParser(String content) {
    return objectMapper.createParser(content);
  }
}
