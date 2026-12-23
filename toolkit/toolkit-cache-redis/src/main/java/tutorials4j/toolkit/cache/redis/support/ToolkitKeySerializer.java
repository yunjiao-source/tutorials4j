package tutorials4j.toolkit.cache.redis.support;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 键序列化器，序列化时统一为键添加前缀。
 *
 * @author YunJiao Yang
 */
@RequiredArgsConstructor
public class ToolkitKeySerializer extends StringRedisSerializer {
  private final String keyPrefix;

  /**
   * 序列化键，并拼接统一前缀。
   *
   * @param value 原始键
   * @return 带前缀的键字节
   * @throws SerializationException 序列化失败时
   */
  @Override
  public byte[] serialize(String value) throws SerializationException {
    return super.serialize(keyPrefix + value);
  }
}
